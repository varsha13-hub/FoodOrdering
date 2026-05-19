# CanteenGo: Deep Technical Architecture

This document outlines the granular, code-level engineering decisions made in the `com.canteengo` Android application. It highlights the concurrency models, data flows, and design patterns utilized.

## 1. The Reactive Data Flow (Lifecycle Aware)
The application utilizes a purely **reactive, event-driven data flow**. Instead of manually polling the database or passing static objects between fragments, the app uses **LiveData**.

**How it works in code:**
* In `CartDao.java`, the database query `LiveData<List<CartItemEntity>> getCartItems();` automatically returns an observable stream of data.
* This stream is pushed up through the `OrderRepository` into the `CartViewModel`.
* Inside `CartFragment`, the UI calls `cartViewModel.getCartItems().observe(getViewLifecycleOwner(), items -> { ... });`.
* **The Technical Benefit:** By tying the observer to the `ViewLifecycleOwner`, Android inherently knows to **stop** sending updates if the Fragment is destroyed or goes to the background. This completely eliminates memory leaks (`OutOfMemory` errors) and `NullPointerExceptions` commonly found when background threads try to update dead Views.

## 2. Abstraction via Repositories
The ViewModels (e.g., `CartViewModel`) **never** talk to the SQLite database directly. Instead, they rely on the `OrderRepository`.

**The Technical Benefit:** 
This enforces the **Separation of Concerns (SoC)** principle. If you decide to transition your storage from the local phone (Room) to the Cloud (Firebase or a REST API), you only need to rewrite the Repository file. The ViewModels, Fragments, and Adapters remain completely untouched.

## 3. Concurrency & Threading (`AppDatabase.java`)
Directly accessing an SQLite database on the Android Main Thread (UI thread) will cause an `Application Not Responding (ANR)` crash. 

To prevent this, `AppDatabase.java` initializes a fixed background thread pool:
```java
public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);
```
When `CartViewModel` requests a write operation (like `addToCart`), the Repository pushes that insert query (`CartDao.insert()`) into the `databaseWriteExecutor`. This ensures the UI remains at a buttery-smooth 60 FPS while heavy disk I/O happens in the background.

## 4. Conflict Strategies (`OnConflictStrategy.REPLACE`)
Inside `CartDao.java`, the insertion method relies on `androidx.room`:
```java
@Insert(onConflict = OnConflictStrategy.REPLACE)
void insert(CartItemEntity item);
```
Because `CartItemEntity` relies on a Primary Key, Room intelligently checks if an item already exists in the cart before trying to insert it. If it does exist, it seamlessly overwrites it (replacing the row). This prevents the app from crashing due to `SQLConstraintViolation` errors.

## 5. UI Lifecycle Handling (View Binding)
Throughout the application, layouts are bound dynamically via `ViewBinding`.
Instead of the slow, runtime-evaluated `findViewById()`, the compiler generates a binding object (e.g. `FragmentMenuBinding`) at compile time. 
* **Type-Safety:** You cannot assign an image URL to a `TextView`, because the binding explicitly knows the XML type.
* **Null-Safety:** You cannot reference a view that doesn't exist in the current layout config.
* **Memory Management:** Inside the Fragment's `onDestroyView()` method, the `binding` object is explicitly set to `null` to garbage-collect the UI elements from memory immediately upon exit.
