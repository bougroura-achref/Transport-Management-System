# ESI-RUN — Transport Management System

A desktop **station console** for an urban public-transport network, written in **Java 17 + JavaFX**.
Staff use it to manage passengers and employees, sell and validate transport passes, and record
complaints against stations and vehicles. All data is saved in plain CSV files.

> 2CP project — Object-Oriented Programming (Java), ESI Algiers.

![Dashboard](docs/screenshots/dashboard.png)

## Features

| Area | What it does |
|---|---|
| **Users & employees** | Add and list passengers (`User`) and staff (`Employee` with a matricule and a function) |
| **Tickets** | Single ticket, **50 DA**, valid only on the day it is bought |
| **Personal cards** | Yearly card, base price **5000 DA**, valid one year. The reduction is chosen automatically: |
| | • `SOLIDARITY` −50 % (person with a handicap) |
| | • `PARTNER` −40 % (employee of the network) |
| | • `JUNIOR` −30 % (under 25) &nbsp;•&nbsp; `SENIOR` −25 % (over 65) |
| | • anyone else → `ReductionImpossibleException` (they buy tickets) |
| **Payment** | Cash, Dahabia card or BaridiMob |
| **Pass validation** | Enter a pass ID → valid / expired (`InvalidPassException`) |
| **Complaints** | Technical, payment, service… with a gravity level, against a station or a vehicle |
| **Auto-suspension** | A station or vehicle (`Suspendable`) is suspended after **more than 3 open complaints**, and reactivated when complaints are resolved |
| **Persistence** | Everything is loaded at start-up and saved on exit to `data/*.csv` |

## Screenshots

| Passes | Pass validation |
|---|---|
| ![Passes](docs/screenshots/passes-list.png) | ![Validation](docs/screenshots/pass-validation.png) |
| **Complaints** | **Users** |
| ![Complaints](docs/screenshots/complaints-list.png) | ![Users](docs/screenshots/users-list.png) |

## Getting started

**Requirements:** JDK 17 or newer (JavaFX is downloaded by Maven, nothing else to install).

```bash
git clone https://github.com/bougroura-achref/Transport-Management-System.git
cd Transport-Management-System

# Windows
mvnw.cmd javafx:run
# Linux / macOS
./mvnw javafx:run
```

Run the unit tests:

```bash
./mvnw test        # or mvnw.cmd test on Windows
```

The tests write to `target/test-data/`, never to your real `data/` folder.

## Project structure

```
src/main/java/transport/
├── core/        domain model and logic
│   ├── Person, User, Employee
│   ├── TransportPass, Ticket, PersonalCard, CardType, PaymentMethod
│   ├── Station, TransportVehicle, Suspendable
│   ├── Complaint, ComplaintService, ComplaintType, GravityLevel
│   ├── AppState            (single shared state of the app)
│   └── CsvPersistence      (load / save CSV files)
├── control/     JavaFX controllers, one per screen
└── ui/App.java  entry point
src/main/resources/transport/ui/   FXML screens + styles/main.css
src/test/java/
├── transport/core/TransportCoreTest.java   JUnit 5 tests
└── demo/        console demos (MainDemo, IntegrationDemo, ComplaintDemo)
data/            sample CSV data (users, passes, stations, vehicles, complaints)
```

## Data files

The console reads and writes the CSV files in `data/` (relative to the working directory).
Use another folder with `-Dtransport.data.dir=<folder>`.

| File | Content |
|---|---|
| `users.csv` | id, first name, last name, birth date, handicap, matricule, function |
| `passes.csv` | id, type, purchase date, price, payment method, owner, card type |
| `stations.csv` / `vehicles.csv` | one name / id per line |
| `complaints.csv` | id, date, reporter, type, target, description, gravity |

The sample data in this repository is fictional.

## OOP concepts used

Abstract classes and inheritance (`Person`, `TransportPass`), interfaces (`Suspendable`,
`Comparable`), enums (`CardType`, `ComplaintType`, `GravityLevel`), custom exceptions, a singleton (`AppState`),
collections and streams, file I/O, and MVC with FXML views and controllers.

## Author

**Achref Bougroura** — [github.com/bougroura-achref](https://github.com/bougroura-achref)
