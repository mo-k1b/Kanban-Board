# Kanban Board

A desktop Kanban board application built with **Java 27**, **JavaFX 27**, and **Maven**. It provides a simple way to organize tasks across four workflow columns and stores the board locally as JSON.

## Features

- Four fixed workflow columns: **To Do**, **In Progress**, **Review**, and **Done**.
- Create, edit, and delete task cards.
- Store a task's title, description, assignee, due date, and priority.
- Move cards between columns and reorder them using drag and drop.
- Search cards by keyword.
- Filter cards by priority and due date (overdue, today, or the next seven days).
- Undo and redo card additions, edits, deletions, and moves.
- Automatically save the board locally and restore it when the application starts.

## Requirements

Install the following before running the application:

- **JDK 27** (the project is configured to compile with Java release 27).
- **Apache Maven**.

JavaFX dependencies are declared in `pom.xml` and are resolved by Maven; a separate JavaFX SDK installation is not normally required when using the Maven commands below.

Check your installed versions:

```bash
java -version
mvn -version
```

## Run the application

1. Open a terminal in the project directory (the directory containing `pom.xml`).
2. Run:

```bash
mvn clean javafx:run
```

Maven will resolve the dependencies, compile the project, and launch the JavaFX application.

## Build and tests

To compile and package the project:

```bash
mvn clean package
```

To run the configured test phase:

```bash
mvn test
```

The project includes JUnit 5 dependencies. No automated test classes are currently included in the source tree.

## Using the application

- Use the add-card control to create a task.
- Open a card to edit its details, or use its delete control to remove it.
- Drag a card to another column to change its workflow status, or drag it within a column to change its order.
- Use the search field and priority/due-date filters to narrow the visible cards.
- Use **Ctrl + Z** to undo and **Ctrl + Y** to redo the last supported card operation.

## Local data storage

The board is saved as a JSON file at:

```text
<User Home>/.kanbanboard/board.json
```

For example, on Windows this is typically:

```text
C:\Users\<username>\.kanbanboard\board.json
```

The application creates the `.kanbanboard` directory and the JSON file when saving the board. If the existing board file is invalid, the application attempts to preserve it as `board.json.broken` and starts with an empty board.

## Project structure

```text
src/
└── main/
    ├── java/
    │   ├── kanbanboard/
    │   │   ├── KanbanApp.java          # JavaFX application entry point
    │   │   ├── Launcher.java           # Main launcher
    │   │   ├── model/                  # Card data and filter/priority types
    │   │   ├── storage/                # JSON persistence
    │   │   ├── undo/                   # Undo/redo management
    │   │   ├── view/                   # JavaFX controllers and card view
    │   │   └── viewmodel/              # Board state and operations
    │   └── module-info.java
    └── resources/
        └── kanbanboard/
            ├── board.fxml
            ├── editor.fxml
            ├── kanban.css
            ├── logo.png
            └── messages.properties

pom.xml
README.md
```

## Technologies and libraries

- Java 27
- JavaFX Controls and FXML 27.0.1
- Maven
- `org.json` 20260522 for JSON serialization and parsing
- JUnit Jupiter 5.12.1 dependencies for testing
