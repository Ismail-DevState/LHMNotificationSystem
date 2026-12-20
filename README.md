# LHM Notification System – Send Treatment Notification

Java implementation of the **Send Treatment Notification** use case for the LH Medical Company (LHM) case study.
Applied Software Engineering (CP6UA19O), Assignment 2, University of West London.

## Features
- Main success flow: notification sent by the patient's preferred channel (Email or SMS) and recorded in their medical history
- A1: missing or invalid contact details → failure logged and follow-up task created for the practitioner
- A2: gateway outage → up to 3 delivery attempts, then failure logged
- Pre-condition checks: unknown patient and patient without an active treatment course are rejected
- Bridge pattern between notification types and delivery channels
- OCL constraints enforced in Java and verified by 41 JUnit 5 tests

## Requirements
- JDK 25 or newer
- Apache Maven (or the Maven bundled with Apache NetBeans)

## How to run
From NetBeans: open the project, Clean and Build, then Run Project (F6).

From the command line, inside the project folder:
```
mvn clean compile exec:java
```

## How to run the tests
From NetBeans: right-click the project → Test (Alt+F6).

From the command line:
```
mvn test
```
Expected result: `Tests run: 41, Failures: 0`.

## Project structure
| Package | Component | Responsibility |
|---|---|---|
| `com.lhm.patientmanagement` | PatientManagement | Patients, practitioners, contact details, medical history |
| `com.lhm.treatment` | TreatmentCourseManager | Treatment course lifecycle, triggers notifications |
| `com.lhm.notification` | NotificationService | Builds notifications, retries, failure logging |
| `com.lhm.delivery` | DeliveryGateway | Email and SMS delivery channels |
| `com.lhm.Main` | – | Loads seed data and runs scenarios 1–10 |

All patient data in this project is made up.
