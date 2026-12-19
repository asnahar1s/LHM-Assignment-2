# LHM: Start Treatment Course

Java implementation of the "Start Treatment Course" use case for Applied Software Engineering (CP6UA19O), Assignment 2.

A receptionist registers or finds a patient, books an appointment, allocates a practitioner, builds a treatment course, produces a cost estimate and notifies the patient. Business rules written in OCL are checked at run time with pre-conditions, post-conditions and invariants.

## What you need

- JDK 17 or newer
- Maven, or Apache NetBeans (which includes Maven)
- An internet connection for the first build, so Maven can download JUnit 5 and JaCoCo

## Run it in NetBeans

1. Choose **File > Open Project** and select this folder.
2. Right-click the project and choose **Run** to see the ten demonstration scenarios.
3. Right-click the project and choose **Test** to run the 80 unit tests.

## Run it from a terminal

```
mvn clean test
mvn compile exec:java
```

The first command runs the tests and writes the coverage report to `target/site/jacoco/index.html`. The second runs the demonstration.

## Where things are

| Path | Contents |
|---|---|
| `src/main/java/lhm2/` | Application code (36 files). Start with `Main.java` and `LHMSystem.java` |
| `src/main/java/lhm2/Contract.java` | The OCL checks: `require`, `ensure`, `invariant` |
| `src/test/java/lhm2/` | The five JUnit 5 test classes |
| `pom.xml` | Maven build file |
