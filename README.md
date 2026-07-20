# To-Do List Manager with Local Storage 

## Project Overview

A robust, desktop-based Java application designed to help users prioritize tasks using the Eisenhower Matrix. Built with Java Swing, this application features full CRUD capabilities, intuitive task sorting, and persistent local CSV storage.

## Visual Showcase

**Application Architecture**
![Java Swing UI and Local CSV Storage Architecture](images/java-swing-architecture.png)
This split-screen view demonstrates the Java Swing frontend user interface alongside the backend Object-Oriented logic, showcasing the Task.java model code within the code editor.

**Working Application Interface**
![Populated Eisenhower Matrix Interface](images/eisenhower-matrix-populated.png)
This image showcases the populated Eisenhower Matrix where tasks are distributed into quadrants based on urgency and importance. It also displays completed tasks with the [DONE] tag and highlights the successful local storage sync status at the bottom of the interface.

## Key Features

* **Eisenhower Matrix UI:** Automatically categorizes tasks into Do First, Schedule, Delegate, and Eliminate based on Urgency and Importance.
* **Local Data Persistence:** Saves the active session to a local CSV file (data/tasks.csv), ensuring data is never lost between application restarts.
* **External File Import:** Users can bulk-import task lists from external .csv files directly into the matrix.
* **Automated Sorting:** Tasks are dynamically sorted chronologically by due date within each matrix quadrant.
* **Context Menus:** Right-click functionality on any task to mark it as [DONE] or delete it from the system.

## Tech Stack

* **Language:** Core Java (JDK 8+)
* **GUI Framework:** Java Swing (javax.swing.*)
* **Data Storage:** Java File I/O (CSV Serialization/Deserialization)
* **Architecture:** Custom Object-Oriented MVC pattern

## Project Structure

```text
To-Do-List-Manager-Local-Storage/
├── src/
│   ├── model/
│   │   └── Task.java
│   └── Main.java
├── data/
│   └── sample_tasks.csv
├── images/
│   ├── java-swing-architecture.png
│   └── eisenhower-matrix-populated.png
├── .gitignore
└── README.md

```

## How to Run Locally

1. **Clone the repository:**
```bash
git clone [https://github.com/m-karthikeya/To-Do-List-Manager-Local-Storage.git](https://github.com/m-karthikeya/To-Do-List-Manager-Local-Storage.git)
cd To-Do-List-Manager-Local-Storage

```

2. **Compile the source code:**
```bash
javac src/Main.java src/model/Task.java

```


3. **Run the application:**
```bash
java -cp src Main

```

## Author

m-karthikeya
