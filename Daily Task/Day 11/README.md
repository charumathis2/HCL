
# Day 11 - AI Integration (Core Java)

## Objective
Use AI-assisted coding to generate, review and improve
Java classes and repository implementations.

## Concepts Covered
- Prompt engineering
- Java POJO
- Encapsulation
- Getters and setters
- equals() and hashCode()
- Defensive copying
- Null validation
- Java Collections
- Repository pattern
- Service layer
- Code review

## Project Features
- Add students
- Search students by ID
- Update students
- Delete students
- Create and manage courses
- In-memory repository implementation

## Run Instructions

Compile:

javac -Xlint:all -d out src\main\java\model\*.java src\main\java\repository\*.java src\main\java\service\*.java src\main\java\app\*.java

Run:

java -cp out app.Main
