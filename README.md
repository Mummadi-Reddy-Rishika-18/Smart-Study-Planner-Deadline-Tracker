# Smart Study Planner & Deadline Tracker

A desktop application built with Core Java and Swing to help students organize academic tasks, monitor deadlines, record study sessions, and review progress. Data is saved locally between runs.

## Features
- Dashboard with total, completed, pending, and overdue task counts.
- Add, edit, delete, search, and complete academic tasks.
- Set subject, due date, description, and High / Medium / Low priority.
- Record study sessions with date, duration, and notes.
- Generate a progress report with completion percentage and total study time.
- Input validation, clear error messages, and local file persistence.

## Technology
Java 17 or later, Swing GUI, OOP, collections, LocalDate, exception handling, file handling, and serialization.

## Project structure
src/main/java/com/smartstudy/
- Main.java
- PlannerFrame.java
- Task.java
- StudySession.java
- PlannerService.java
- DataStore.java

The data folder is created automatically at runtime and stores saved records.

## Run (Windows, Linux, or macOS)
Install JDK 17 or later. From the project root, run:

    javac -d out src/main/java/com/smartstudy/*.java
    java -cp out com.smartstudy.Main

## Validation examples
- Empty task title or subject is rejected.
- Invalid date format is rejected; use YYYY-MM-DD.
- Study duration must be a whole number from 1 to 1440 minutes.
- Future dates are not accepted for logged study sessions.
- Invalid priority values are rejected by the service layer.

## Main modules
1. Task Management: create, update, delete, search, and complete tasks.
2. Deadline Tracking: identify pending and overdue tasks.
3. Study Session Log: record subject, date, duration, and notes.
4. Progress Reporting: calculate task completion and study time.
5. Data Storage: save and load records locally.

## Future enhancements
Calendar view, reminders, weekly study goals, CSV/PDF export, and a database-backed version.
