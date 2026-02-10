Library Management System (LMS) - Microservices

A Spring Boot-based library system using a decoupled architecture. The LMS-API handles core business logic, while the LMS-Notifier handles asynchronous email notifications via RabbitMQ.
🏗 System Architecture

    LMS-API: RESTful service for managing books, members, and rentals.

    LMS-Notifier: Independent consumer that listens for return events.

    RabbitMQ: Message broker for inter-service communication.

    MySQL: Primary persistence layer for library data.

🚀 Getting Started
1. Prerequisites

   Java 17 or higher

   Maven 3.8+

   MySQL 8.0

   RabbitMQ (Running on port 5672, Management UI on 15672)

2. Infrastructure Setup
   MySQL

   Create a database named lms.

   Update application.properties in both lms-api and lms-notifier with your MySQL username and password.

RabbitMQ

    Ensure RabbitMQ is running.

    The application will automatically create the lms_exchange and return_notification_queue upon startup.

🛠 Installation & Running
Step 1: Build the Project

Run this command from the root directory to compile all modules:
Bash

mvn clean install

Step 2: Start the Services

You must start the components in the following order:

    Start the API:
    Bash

    java -jar lms-api/target/lms-api-1.0-SNAPSHOT.jar

    Start the Notifier (Consumer):
    Bash

    java -jar lms-notifier/target/lms-notifier-1.0-SNAPSHOT.jar

🧪 Testing the Workflow

    Open RabbitMQ Dashboard: Navigate to http://localhost:15672 (Guest/Guest).

    Trigger a Return: Send a POST request via Postman:

        URL: http://localhost:8080/api/rentals/return

        Body:
        JSON

        {
          "bookId": 1,
          "timestamp": "12:00"
        }

    Verify: Watch the console of the lms-notifier. You should see the notification logic processing the message for members on the wishlist.
    
    Swagger-UI: http://localhost:8080/swagger-ui/index.html

📁 Project Structure

    lms-model: Shared JPA entities (Book, Member, Wishlist).

    lms-data: Shared Database Access code

    lms-service: Core business logic and repositories.

    lms-api: REST Controllers and API configuration.

    lms-notifier: RabbitMQ listeners and Email notification logic.