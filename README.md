# Java Library Management System

A console-based Library Management System built in Java demonstrating Object-Oriented Programming (OOP), the Java Collections Framework, Custom Exception Handling, and File I/O persistence.

## Key Concepts Applied
- **OOP Architecture:** Abstract `LibraryItem` base class extended by `Book` (Encapsulation, Inheritance, Abstraction, Polymorphism).
- **Java Collections:** `HashMap<String, LibraryItem>` for $O(1)$ book lookups by ID, and `ArrayList` with `Comparator` sorting for catalog listing and keyword search.
- **Exception Handling:** Custom `LibraryException` class to handle invalid IDs, duplicate book issues, and invalid returns gracefully.
- **Persistence:** Java Serialization (`ObjectOutputStream` / `ObjectInputStream`) to save and restore catalog state across sessions.

## How to Run
```bash
javac LibraryManagementSystem.java
java LibraryManagementSystem
