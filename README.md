# Library Management System

A Java Swing desktop project for managing library book records.

## Features
- Add, search, update and delete books
- Issue and return books
- Display total and available copies
- Prevent duplicate Book IDs
- Validate required fields and copy counts
- Prevent deleting a book while copies are issued

## Technologies
- Java
- Java Swing
- Eclipse / IntelliJ IDEA / NetBeans

## Project structure
- `main.Main` - application entry point
- `model.Book` - book data model
- `service.LibraryService` - book management logic
- `ui.LibraryManagementGUI` - graphical interface

## Run in Eclipse
1. Extract this ZIP.
2. Create a Java Project named `LibraryManagementSystem`.
3. Copy the `src` folder into the project.
4. Run `main.Main` as a Java Application.

## Note
This starter version stores data in memory. Records are cleared when the app closes. Database or file storage can be added later.
