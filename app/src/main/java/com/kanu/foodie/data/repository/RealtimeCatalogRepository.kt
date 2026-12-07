package com.kanu.foodie.data.repository

import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.ValueEventListener
import com.kanu.foodie.data.local.entity.RestaurantEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/** Defaultable DTO allows Firebase's Java mapper to construct records from RTDB snapshots. */
@IgnoreExtraProperties
data class RealtimeRestaurantRecord(
    val id: Long = 0,
    val name: String = "",
    val category: String = "",
    val rating: Double = 0.0,
    val deliveryTime: String = "",
    val deliveryFee: Double = 0.0,
    val imageUrl: String = "",
    val description: String = "",
    val isPopular: Boolean = false
) {
    fun toEntity(key: String?): RestaurantEntity? {
        val restaurantId = id.takeIf { it > 0 } ?: key?.toLongOrNull() ?: return null
        if (name.isBlank() || category.isBlank()) return null

        return RestaurantEntity(
            id = restaurantId,
            name = name,
            category = category,
            rating = rating,
            deliveryTime = deliveryTime,
            deliveryFee = deliveryFee,
            imageUrl = imageUrl,
            description = description,
            isPopular = isPopular
        )
    }
}

/** Read-only catalog port; writes are reserved for trusted restaurant-management tooling. */
interface RealtimeCatalogRepository {
    fun observeRestaurants(): Flow<List<RestaurantEntity>>
}

/** Listens only to the restaurant node and maps snapshots to the app's existing entity. */
class FirebaseRealtimeCatalogRepositoryImpl : RealtimeCatalogRepository {
    private val restaurantsReference: DatabaseReference by lazy {
        val databaseUrl = requireNotNull(FirebaseApp.getInstance().options.databaseUrl) {
            "Firebase Realtime Database URL is missing from the app configuration."
        }
        FirebaseDatabase.getInstance(databaseUrl).getReference("restaurants")
    }

    override fun observeRestaurants(): Flow<List<RestaurantEntity>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val restaurants = snapshot.children.mapNotNull { child ->
                    child.getValue(RealtimeRestaurantRecord::class.java)?.toEntity(child.key)
                }
                trySend(restaurants)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        restaurantsReference.addValueEventListener(listener)
        awaitClose { restaurantsReference.removeEventListener(listener) }
    }.distinctUntilChanged()
}
