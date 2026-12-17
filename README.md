# CareBridge – A Verified Medical Crowdfunding and Assistance Platform

## About the Project

CareBridge is a web-based medical crowdfunding and assistance platform designed to help financially disadvantaged patients receive financial support for their medical treatments.
CareBridge is a platform designed to help genuine patients who need financial assistance for medical treatment by providing a structured and verified process.

The platform connects patients, their relatives, hospitals, and donors through a transparent and verified process. It aims to build trust in medical fundraising by ensuring that medical documents are reviewed and approved before they become visible to donors.

Unlike traditional crowdfunding platforms, CareBridge focuses on medical document verification, hospital involvement, and administrative approval to maintain transparency and credibility.

## Problem Statement

Many patients suffering from serious diseases face difficulties in arranging funds for expensive medical treatments. Although online crowdfunding platforms provide financial assistance, donors may have concerns regarding the authenticity of medical information and fundraising requests.

CareBridge addresses this problem by introducing a structured verification process involving hospitals and administrators before medical campaigns are made available to donors.

## Objectives

- Help financially weak patients raise funds for medical treatment.
- Provide a trusted platform for medical fundraising.
- Allow relatives to register and manage multiple patients.
- Enable hospitals to upload medical documents with patient consent.
- Verify medical documents through hospital and admin approval.
- Allow donors to contribute towards verified medical campaigns.
- Maintain transparency throughout the fundraising process.

## User Roles

### 1. Patient / Relative
- Register and manage patient profiles.
- Allow relatives to register multiple patients.
- Provide necessary medical information.
- Give consent for hospital document uploads.
- Track campaign and donation details.

### 2. Hospital
- Access relevant patient information with proper authorization.
- Upload medical documents after receiving patient consent.
- Participate in the medical document verification process.

### 3. Donor
- View approved medical campaigns.
- Access verified medical information.
- Contribute funds to patients.
- View relevant donation information.

### 4. Admin
- Manage users and applications.
- Review patient and hospital submissions.
- Approve or reject medical documents.
- Manage and activate campaigns.
- Monitor platform activities and payments.

## Key Features

- Role-based authentication and access.
- Patient and relative management.
- Multiple patient registration by relatives.
- Patient consent-based document submission.
- Medical document verification.
- Hospital and admin approval workflow.
- Verified medical fundraising campaigns.
- Campaign activation and management.
- Donation and payment management.
- Patient account management.

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL |
| ORM | Hibernate / Spring Data JPA |
| API Development | REST APIs |
| Authentication | JWT (if implemented) |
| Build Tool | Maven |
| Server | Embedded Apache Tomcat |
| Development Tools | Eclipse / VS Code |

## System Workflow

1. A patient or relative registers on the platform.
2. The relative can register one or more patients.
3. The patient provides consent for medical document submission.
4. The hospital uploads the required medical documents.
5. The submitted documents go through hospital verification and administrative approval.
6. Once approved, the verified medical information can be used for fundraising.
7. The admin reviews and activates the campaign.
8. Donors can view approved campaigns and contribute financially.
9. Donations are directed towards the patient's account.

## Project Structure

```text
CareBridge/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/CareBridge/CareBridge/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       ├── config/
│   │   │       └── CareBridgeApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       └── templates/
│   │
│   └── test/
│
├── pom.xml
├── .gitignore
└── README.md
```

*Note: The structure above is illustrative. Adjust it according to the actual folders and packages in your project.*

## Installation and Setup

### Prerequisites

Make sure the following software is installed:

- Java JDK 17
- Maven
- MySQL Server 8.0 or above
- Eclipse IDE or VS Code
- Git

### Step 1: Clone the Repository

```bash
git clone https://github.com/YOUR-USERNAME/CareBridge.git
```

### Step 2: Open the Project

Open the cloned CareBridge folder in Eclipse or VS Code as a Maven project.

### Step 3: Configure MySQL

Create the database:

```sql
CREATE DATABASE CareBridge;
```

Configure your database credentials in your local application configuration.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/CareBridge
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Do not commit actual database passwords or secret keys to GitHub.

### Step 4: Build the Project

```bash
mvn clean install
```

### Step 5: Run the Application

```bash
mvn spring-boot:run
```

The application will run at:

http://localhost:8080

## Future Enhancements

- Integration with a secure online payment gateway.
- Cloud-based document storage.
- Email and SMS notifications.
- Advanced donation tracking.
- Improved reporting and analytics.
- Deployment on a cloud platform.

## Project Status

**Completed**

CareBridge is being developed as a Java Full Stack project with a focus on verified medical fundraising, secure access, and transparent donation management.

## Author

**Dhanashree Sadashiv Kharat**

B.Tech – Artificial Intelligence and Machine Learning

---

*CareBridge – Connecting Hope with Help.*
