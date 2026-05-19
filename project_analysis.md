# Project Analysis: CanteenGo (FoodOrdering)

The **FoodOrdering** project (packaged as `com.canteengo`) is a modern Android application built in **Java**. It simulates a canteen or restaurant food ordering system where users can browse menus from different food counters, add items to their cart, make payments, and track their order histories. 

Below is a deep explanation of its architecture, tech stack, and logic.

## 1. Architectural Pattern: MVVM (Model-View-ViewModel)
The project strictly adheres to the **MVVM architectural pattern**, which separates the user interface logic from the business and data logic. It contains the following core packages:

* **`ui` (View)**: Contains the visual elements (Fragments, Activities, Adapters). The app uses a **Single Activity Architecture** (`MainActivity.java`) combined with Android's Navigation Component. The UI switches between multiple Fragments (like `MenuFragment`, `CartFragment`, `PaymentFragment`) using a Bottom Navigation bar.
* **`viewmodel` (ViewModel)**: Acts as the intermediary between the UI and the data. The ViewModels (`MenuViewModel`, `CartViewModel`, `OrderViewModel`) expose LiveData to the UI so that the UI updates automatically when data changes.
* **`repository` (Repository)**: Centralizes data fetching. The Repositories (`MenuRepository`, `OrderRepository`) decide whether to fetch data from the local database or provide mocked data.
* **`db` and `model` (Model)**: Represents the schemas for the SQLite local database as well as standard Java objects (`MenuItem`, `CartItem`, `Order`).

## 2. Tech Stack and Libraries
The app leverages modern and robust libraries (visible in `build.gradle.kts`):
* **Room Database**: An SQLite object mapping library used for local data persistence. It allows saving cart items, menu items, and order histories efficiently over app restarts.
* **Navigation Component**: Manages complex fragment transitions, backstack management, and safe argument passing between fragments.
* **ViewBinding**: Used to safely and cleanly map UI layout resources (`XML`) to Java code without using the outdated `findViewById()`.
* **Glide**: Integrated to asynchronously load and display beautiful food images from URLs (e.g. Unsplash links).
* **Retrofit & Gson**: Configured in the build settings, suggesting that while the app currently uses mock local data, it is structurally prepared to fetch data from a live backend REST API in the future.

## 3. Data Flow & Structure

### The Database Engine (`AppDatabase.java`)
The local Room Database has 3 main tables accessed through their respective DAOs (Data Access Objects):
1. **`MenuDao`**: Caches and queries available food items (`MenuItemEntity`).
2. **`CartDao`**: Stores the items currently placed by the user in their active cart (`CartItemEntity`).
3. **`OrderDao`**: Records historical orders placed by the user (`OrderEntity`).

Operations inside the database happen asynchronously via a background thread pool (`databaseWriteExecutor`) with 4 threads, ensuring the UI remains smooth and does not block while reading/writing.

### The Mock Seed (`MockMenuData.java`)
Because the application doesn't currently rely on a live backend server, the app is pre-seeded with dummy data. There are 4 defined "Counters" serving different categories:
* **Counter 1: Beverages** (Cold Coffee, Fruit Juice, Masala Tea)
* **Counter 2: Fast Food** (Veg Burger, French Fries, Veg Pizza)
* **Counter 3: North Indian** (Paneer Tikka, Chole Bhature, Dal Makhani)
* **Counter 4: South Indian** (Masala Dosa, Idli Sambhar, Vada)

Each item comes with a name, description, price, category, and an image URL provided by Unsplash.

## 4. User Journey and Logic Walkthrough

When the user launches the application, this is what happens internally:
1. **Launch**: `MainActivity` loads and sets up the Bottom Navigation bar attached to the `NavHostFragment`. It defaults to loading the `MenuFragment`.
2. **Browsing**: The `MenuFragment` asks the `MenuViewModel` for food. The ViewModel requests data from the `MenuRepository`, which serves up the list of items from `MockMenuData` and renders them in a `RecyclerView` using the `MenuAdapter`.
3. **Adding to Cart**: When a user taps a food item, the `CartViewModel.addToCart()` method triggers. It packages the food details into a `CartItemEntity` and uses `CartDao` to save it directly to the local Room database. 
4. **Review and Checkout**: Navigating to the `CartFragment` queries the database for all active cart items. Once satisfied, the user can proceed to the `PaymentFragment` and ultimately the `OrderConfirmationFragment`. Upon successful order creation, the records in the `CartDB` are cleared and moved over to the `OrderDB`.
5. **Order Tracking**: The `OrderStatusFragment` and `OrderHistoryFragment` pull from the `OrderDao` to show users what they bought.
