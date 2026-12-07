# AI Agent Instruction: Android Food Delivery App with Registration & Room Database

## Core Objective
Build a clean, production-ready Android application in **Kotlin and Jetpack Compose** that implements:
1. **Registration Form** with strict input validation.
2. **Food Delivery App Module** featuring restaurant browsing, real-time tracking simulation, group ordering/bill splitting, and scheduled orders.
3. **Local Database:** Android **Room Database** as the single source of truth for all persistence.

---

## Tech Stack Requirements
- **Language:** 100% Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Local Database:** Room Database with Kotlin Coroutines & `Flow` / `StateFlow`
- **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
- **Navigation:** Jetpack Compose Navigation

---

## Part 1: Registration Form & Validation (Image 1 Specs)
Create a registration screen with real-time state validation:
- **User ID:** Required, length 5 to 12 characters.
- **Password:** Required, length 7 to 12 characters.
- **Name:** Required, alphabetic characters only (`Regex("^[a-zA-Z ]+$")`).
- **Address:** Optional.
- **Country:** Required, must select a valid option from a dropdown/spinner.
- **ZIP Code:** Required, numeric only (`Regex("^[0-9]+$")`).
- **Email:** Required, valid email pattern.
- **Sex:** Required, Radio buttons (Male/Female).
- **Language:** Required, Checkboxes (English / Non-English) - at least one checked.
- **About:** Optional.
- **Action:** On successful validation, save `UserEntity` to Room Database and navigate to the Food Delivery Dashboard.

---

## Part 2: Food Delivery App Module (Topic 1 Specs)

### 1. Room Database Entities & DAOs
Implement the following Room entities:
- `UserEntity`: User profile data from the registration form.
- `RestaurantEntity`: `id`, `name`, `category`, `rating`, `imageUrl`.
- `MenuItemEntity`: `id`, `restaurantId`, `name`, `price`, `description`.
- `GroupCartEntity`: `id`, `hostUserId`, `status` (active/locked).
- `GroupCartItemEntity`: `id`, `cartId`, `userId`, `userName`, `itemName`, `price`, `quantity`.
- `ScheduledOrderEntity`: `id`, `restaurantName`, `itemsSummary`, `totalPrice`, `deliveryTime`, `status`.

DAOs must return reactive streams using `Flow<List<T>>` for real-time UI updates.

### 2. Core Screens & Features
- **Home / Restaurant Browse Screen:** List restaurants and filter by categories. Clicking a restaurant opens its menu.
- **Menu & Cart Screen:** Add individual items or initialize a **Group Order Session**.
- **Group Ordering & Bill Splitting:**
    - Generate a shareable cart code/link.
    - Allow multiple users (simulated locally via user profiles) to add items to the same `cartId`.
    - Display a live breakdown showing each person's individual subtotal and the total shared bill.
- **Real-Time Order Tracker & Geofencing Simulation:**
    - Screen displaying a map or simulated path showing the delivery driver moving toward the user's address.
    - Trigger a mock geofence alert when the driver enters a 500m radius (displaying a notification banner: *"Your delivery driver is nearby!"*).
- **Scheduled Orders Screen:** Select a future date/time slot, save it to `ScheduledOrderEntity`, and view active scheduled orders.

---

## Project Structure
Organize clearly into layers:
```text
com.kanu.foodie/
├── data/
│   ├── local/ (Entities, DAOs, AppDatabase)
│   └── repository/
├── ui/
│   ├── registration/
│   ├── home/
│   ├── cart/
│   ├── tracking/
│   └── scheduled/
└── navigation/
use design reference.jpg