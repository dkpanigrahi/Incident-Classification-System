# Incident Classification System

A Spring Boot application designed to process text documents (PDFs or raw text) and intelligently classify their contents into various incident topics. The system utilizes a hybrid classification approach combining traditional keyword matching with advanced Large Language Model (LLM) analysis via the Groq API.

## 🚀 Features

- **Document Processing**: Support for uploading PDF files or submitting raw text for immediate classification.
- **Hybrid Classification Engine**: Utilizes both keyword-based heuristics (weight: 0.6) and LLM-powered analysis (weight: 0.4) to determine the most accurate incident topic.
- **Groq AI Integration**: Integrated with the Groq API utilizing the `mixtral-8x7b-32768` model for fast and intelligent text classification.
- **Interactive Dashboard**: Provides an overview of classification metrics including total processed documents, total text chunks analyzed, and an overall topic distribution breakdown.
- **Topic Management**: API endpoints available to define and manage custom incident topics.
- **API Documentation**: Interactive Swagger UI is available for simple API navigation and testing.

## 🛠️ Technology Stack

- **Java**: 17
- **Framework**: Spring Boot 3.5.x
- **Database**: MySQL with Spring Data JPA & Hibernate
- **PDF Parsing**: Apache PDFBox 3.0.x
- **LLM Integration**: Groq API (Chat Completions)
- **API Docs**: Springdoc OpenAPI / Swagger UI
- **Utilities**: Lombok

## ⚙️ Configuration & Setup

### 1. Database Configuration
Ensure you have a MySQL server running locally on port 3306. The application is configured to create the database automatically if it doesn't exist:
```yaml
spring.datasource.url=jdbc:mysql://localhost:3306/incident_classification_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
```
*(You can modify these credentials in `src/main/resources/application.yml`)*

### 2. Groq API Key Setup
To enable the LLM classification, you must provide a valid Groq API key in your `application.yml` file:
```yaml
app:
  groq:
    api-key: your_groq_api_key_here
```

### 3. Running the Application
You can run the application directly via Maven:
```bash
mvn spring-boot:run
```

The server will start on port `8080`.

## 🌐 API Endpoints

Once the application is running, you can access the following core API endpoints:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Documents API**: `/api/documents`
  - `POST`: Process a new document (accepts `file` as MultipartFile or `rawText` as String)
  - `GET /{id}/results`: Retrieve classification results for a specific document
- **Dashboard API**: `/api/dashboard`
  - `GET`: Retrieve system metrics and topic distribution
- **Topics API**: `/api/topics`
  - Manage classification mappings and expected topics.

## 📝 License

This project is licensed under the MIT License.
