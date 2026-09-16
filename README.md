# IT Support Ticket Management System

| | |
|---|---|
| **Unit** | ICT711 Programming and Algorithms |
| **Assessment** | Assessment 4 – Individual Java Application |
| **Author** | Azizul Haque Rabbi |
| **Student ID** | 20028062 |
| **Language** | Java 17 |
| **Build system** | Maven |
| **GUI framework** | Java Swing |
| **Storage** | CSV file |

## 1. Project Overview

The IT Support Ticket Management System helps an internal IT team record, track, and manage support requests raised by staff. It allows tickets to be added, viewed, updated, deleted, searched, sorted, and saved to or loaded from a CSV file, so a support desk can keep an organised, persistent record of open and resolved issues.

At startup, the user chooses how they want to work with the system: through a **Graphical Interface (GUI)** built with Java Swing, or through a **Text-Based Interface (TBI)** running in the console. Both interfaces operate on the same underlying ticket data and logic, so either one can be used interchangeably.

## 2. Key Features

- Add, view, update, and delete tickets.
- Search for a ticket by ID using a manually implemented **binary search**.
- Search for tickets by keyword using a manually implemented **linear search**.
- Sort tickets by ID, priority, status, or newest date using a manually implemented **merge sort**.
- Save tickets to, and load tickets from, a CSV file.
- Input validation on every ticket field, with clear dialogs (GUI) or console messages (TBI) for success and error cases.
- Safe handling of file errors, so a missing or invalid CSV file cannot silently erase existing tickets.
- A shared backend (`TicketManager`, `SortingAlgorithms`, `SearchingAlgorithms`, `FileManager`, `InputValidator`) used identically by both the GUI and the TBI.

## 3. Requirements

- Java Development Kit (JDK) 17 or newer.
- Either:
  - VS Code with the **Extension Pack for Java**, or
  - Apache Maven installed, for command-line building and testing.

## 4. How to Run in VS Code

1. Open the project folder in VS Code.
2. Allow VS Code to import the Maven project if prompted.
3. Open `src/main/java/itsupport/Main.java`.
4. Run the `main` method (using the **Run** option above the method, or the Run/Debug panel).
5. When the interface-selection dialog appears, choose **Graphical Interface** or **Text-Based Interface**.

If you select the Text-Based Interface, make sure it runs in VS Code's **integrated terminal** (this is the default for "Run Java" in the Java extension). The TBI reads keyboard input from the console, and some alternative run configurations do not forward keyboard input correctly.

## 5. Command-Line Instructions

If Maven is installed:

```
mvn clean compile
java -cp target/classes itsupport.Main
```

If Maven is not installed, the project can still be compiled and run directly with the JDK. From the project root, using PowerShell:

```
$files = Get-ChildItem -Recurse src\main\java -Filter *.java | ForEach-Object FullName
New-Item -ItemType Directory -Force out | Out-Null
javac -d out $files
java -cp out itsupport.Main
```

Note: `java -jar target/it-support-ticket-system-1.0-SNAPSHOT.jar` will **not** run the application. The jar built by `mvn package` does not currently declare a `Main-Class` in its manifest, so the application must be launched with `java -cp ...` as shown above, not with `java -jar`.

## 6. Using the Application

### Graphical Interface

- The table in the centre of the window lists every ticket, with columns for ID, Requester, Issue, Category, Priority, Status, Created Date, and Description.
- The **Search** section searches by Ticket ID or Keyword; **Show All** restores the full list.
- The **Sort** section re-orders the table by Ticket ID, Priority, Status, or Newest Date.
- The action buttons along the bottom perform **Add Ticket**, **Update Ticket** (requires a selected row), **Delete Ticket** (requires a selected row, with confirmation), **Save Tickets**, **Load Tickets**, and **Exit**.
- The status bar at the very bottom shows the total number of tickets currently stored.

### Text-Based Interface

The TBI presents a numbered menu:

```
1. Add Ticket
2. View All Tickets
3. Update Ticket
4. Delete Ticket
5. Search Ticket by ID
6. Search Tickets by Keyword
7. Sort Tickets
8. Save Tickets
9. Load Tickets
0. Exit
```

### Saving and Loading

- **Save** writes every ticket to a file named `tickets.csv` in the current working directory.
- **Load** reads tickets back from `tickets.csv`. If tickets are already loaded in memory, the application first asks for confirmation, because loading replaces the current list. The current list is only replaced after the file has been read successfully — if the file is missing or invalid, nothing is changed.

## 7. Sorting and Searching Algorithms

All sorting and searching logic is implemented manually rather than relying on Java's built-in utilities.

| Algorithm | Used for | Time complexity | Notes |
|---|---|---|---|
| Merge sort | Sort by ID, priority, status, newest date | O(n log n) | O(n) auxiliary space |
| Binary search | Search by ticket ID | O(log n) | Requires the list to be sorted by ID first (the application always sorts before searching) |
| Linear search | Search by keyword | O(n) | Compares the keyword against every ticket field, one ticket at a time |

`Collections.sort`, `List.sort`, `Arrays.sort`, `Collections.binarySearch`, and Java streams are not used anywhere in the sorting or searching logic.

## 8. Project Structure

```
ITSupportTicketSystem/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/java/itsupport/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── Ticket.java
    │   │   ├── Priority.java
    │   │   └── TicketStatus.java
    │   ├── service/
    │   │   ├── TicketManager.java
    │   │   ├── SortingAlgorithms.java
    │   │   └── SearchingAlgorithms.java
    │   ├── storage/
    │   │   └── FileManager.java
    │   ├── ui/
    │   │   ├── GuiInterface.java
    │   │   └── TextInterface.java
    │   └── util/
    │       └── InputValidator.java
    └── test/java/itsupport/
        └── TicketSystemTest.java
```

- **model** – the `Ticket` data class and the `Priority` / `TicketStatus` enumerations.
- **service** – `TicketManager` (add/find/update/delete/replace tickets), `SortingAlgorithms` (manual merge sort), and `SearchingAlgorithms` (manual binary and linear search).
- **storage** – `FileManager`, which saves and loads tickets as CSV.
- **ui** – `GuiInterface` (Swing) and `TextInterface` (console), the two selectable front ends.
- **util** – `InputValidator`, shared validation rules used by the model, service, and storage layers.
- **test** – `TicketSystemTest`, the JUnit 5 test suite.

## 9. Testing

The project uses **JUnit 5**. `TicketSystemTest` contains **25 automated tests**, grouped into nested test classes covering:

- `TicketManager` (add, find, update, delete, and their edge cases)
- `SortingAlgorithms` (ID, priority, status, and newest-date ordering, and that no records are lost)
- `SearchingAlgorithms` (binary search hits/misses, keyword search including case-insensitivity)
- `FileManager` (saving and loading, special characters in CSV fields, missing-file handling)
- `InputValidator` (rejection of invalid IDs, blank text, and short descriptions)

File-based tests use JUnit's `@TempDir`, so they never read or write the real `tickets.csv` used by the running application.

If Maven is installed, the full suite can be run with:

```
mvn test
```

(Maven is not guaranteed to be installed on every computer; where it isn't, the tests can instead be run from an IDE with JUnit 5 support, such as VS Code's Java Test Runner.)

## 10. Data File

Tickets are stored in `tickets.csv` with the following header and column order:

```
ticketId,requesterName,issueTitle,category,priority,status,createdDate,description
```

Text fields are wrapped in quotation marks, and any quotation mark inside a field's own text is doubled (`"` becomes `""`) so that commas and quotation marks within a requester name, title, or description do not break the CSV format.

`tickets.csv` is created only while the application runs (via Save) — it is not part of the source code, is intentionally excluded from version control through `.gitignore`, and should not be included when submitting this project.

## 11. Error Handling

The application validates input and handles failures rather than allowing them to crash the program or silently lose data:

- Adding a ticket with a duplicate ID is rejected.
- Invalid or blank required fields (including a description that is too short) are rejected with a clear message.
- Searching for, updating, or deleting a ticket ID that does not exist is reported clearly instead of failing unexpectedly.
- Loading from a missing or invalid CSV file raises a clear error instead of returning an empty list.
- A failed or cancelled load never replaces the tickets already held in memory.

## 12. Academic Note

As required by the ICT711 algorithms component of this assessment, merge sort, binary search, and linear search were implemented manually rather than using Java's built-in sorting or searching utilities (such as `Collections.sort`, `Arrays.sort`, `Collections.binarySearch`, or streams).
