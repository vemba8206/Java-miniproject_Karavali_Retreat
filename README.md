# 🏨 Karavali Retreat — Hotel Management System

> A modern, fully-functional JavaFX desktop application for managing hotel operations including rooms, guests, bookings, and billing.

---

## 📋 Overview

**Karavali Retreat Hotel Management System** is a standalone JavaFX desktop application built with Java 21. It provides a complete hotel management workflow — from room setup and guest registration to booking management and invoice generation — all without requiring a database.

---

## ✨ Features

- **Dashboard** — Live stats: total rooms, occupancy rate, revenue (monthly & lifetime)
- **Room Management** — Add, edit, delete rooms with type (Single/Deluxe/Suite) and price
- **Guest Management** — Register, search, edit, and delete guest records
- **Booking System** — Create bookings, preview charges, checkout, and cancel reservations
- **Billing & Invoicing** — Auto-generated bills on checkout with tax calculation (12%); save invoices as `.txt` files
- **Data Persistence** — All data saved locally using Java Serialization (no database needed)

---

## 🗂️ Project Structure

```
karavaliretreat/
├── pom.xml
└── src/main/
    ├── java/com/karavaliretreat/
    │   ├── MainApp.java                  # Application entry point
    │   ├── controller/
    │   │   ├── MainController.java       # Tab navigation + dashboard stats
    │   │   ├── RoomController.java       # Room CRUD + search/sort
    │   │   ├── CustomerController.java   # Guest CRUD + search
    │   │   ├── BookingController.java    # Booking create/checkout/cancel
    │   │   └── BillingController.java    # Invoice view + save to file
    │   ├── model/
    │   │   ├── Room.java                 # Room entity (RoomType, RoomStatus enums)
    │   │   ├── Customer.java             # Guest entity
    │   │   ├── Booking.java              # Booking entity (BookingStatus enum)
    │   │   └── Bill.java                 # Invoice entity (auto-calculates tax)
    │   ├── service/
    │   │   ├── HotelService.java         # All business logic (Singleton)
    │   │   └── DataStore.java            # File I/O using serialization
    │   └── util/
    │       └── AlertUtil.java            # Reusable JavaFX alert dialogs
    └── resources/com/karavaliretreat/
        ├── fxml/                         # UI layouts (one per module)
        │   ├── MainView.fxml
        │   ├── RoomView.fxml
        │   ├── CustomerView.fxml
        │   ├── BookingView.fxml
        │   └── BillingView.fxml
        └── css/
            └── style.css                 # Dark luxury theme
```

---

## 🏗️ Architecture

The project follows a clean **MVC (Model-View-Controller)** architecture with a service layer:

```
FXML (View) ←→ Controller ←→ HotelService (Business Logic) ←→ DataStore (Persistence)
                                        ↕
                                     Models
                            (Room, Customer, Booking, Bill)
```

- **Models** — Plain Java classes implementing `Serializable`
- **Controllers** — JavaFX controllers implementing `Initializable`; each tied to one FXML view
- **HotelService** — Singleton class containing all business logic
- **DataStore** — Handles serialization/deserialization to `.dat` files
- **AlertUtil** — Utility class for showing JavaFX dialogs

---

## 🚀 Getting Started

### Prerequisites

- Java 21 (JDK)
- Maven 3.8+

### Run the Application

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/karavaliretreat.git
cd karavaliretreat

# Run with Maven
mvn javafx:run
```

### Build JAR

```bash
mvn package
```

---

## 💾 Data Storage

All data is saved automatically to `~/KaravaliRetreatData/` (your home directory):

| File | Contents |
|---|---|
| `rooms.dat` | Room records |
| `customers.dat` | Guest records |
| `bookings.dat` | Booking records |
| `bills.dat` | Bill records |
| `Invoice_INV*.txt` | Saved invoice text files |

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Core language |
| JavaFX | 21.0.2 | GUI framework |
| Maven | 3.8+ | Build tool |
| Java Serialization | — | Data persistence |

---

## 📚 OOP Concepts Used

| Concept | Implementation |
|---|---|
| Encapsulation | All model classes use private fields + getters/setters |
| Inheritance | — |
| Enumerations | `Room.RoomType`, `Room.RoomStatus`, `Booking.BookingStatus` |
| Singleton Pattern | `HotelService.getInstance()` |
| Serialization | All models implement `Serializable`; saved via `ObjectOutputStream` |
| Collections Framework | `ArrayList`, `List`, `Optional`, Streams |
| Generics | `List<Room>`, `ObservableList<Bill>`, `Optional<Customer>` |
| JavaFX MVC | FXML + Controllers + Service layer |
| Exception Handling | `try-catch` throughout service and controllers |

---

## 👨‍💻 Author

**Your Name** — [your.email@example.com]

*Developed as part of the Object-Oriented Software Design Lab (OSDL) — Week 10 Final Project*

---

## 📄 License

This project is for educational purposes.
