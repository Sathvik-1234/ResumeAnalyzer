# ResumeAnalyer

A full-stack PDF resume text extraction and preprocessing application built with a **Spring Boot** REST backend (`backend/`) and a **React + Vite** frontend (`Frontend/`).

It accepts PDF resume uploads, extracts text page by page with Apache PDFBox, cleans and normalizes formatting noise, groups content under recognized resume headings, and splits sections into overlapping text chunks ready for downstream processing.

> **Current scope:** The project currently handles PDF upload, text extraction, cleaning, section segmentation, and chunking. It does not yet score resumes, match resumes against job descriptions, persist data to a database, or invoke an AI/LLM service.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [How It Works](#how-it-works)
  - [Backend Processing Pipeline](#backend-processing-pipeline)
  - [Frontend Behavior](#frontend-behavior)
- [API Reference](#api-reference)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Run the Backend](#run-the-backend)
  - [Run the Frontend](#run-the-frontend)
  - [Tests, Build, and Linting](#tests-build-and-linting)
- [Current Limitations & Developer Notes](#current-limitations--developer-notes)

---

## Features

- **Web Upload UI (`Frontend/`)**: Select a `.pdf` file in the browser, submit it to the backend API, and inspect the uploaded filename, total page count, and cleaned extracted text.
- **Page-by-Page PDF Extraction**: Reads uploaded PDFs using Apache PDFBox (`PDFTextStripper`) one page at a time.
- **Text Cleaning & Normalization**: Applies Unicode `NFKC` normalization, standardizes line endings, strips control characters, normalizes whitespace and punctuation spacing, and collapses excessive blank lines.
- **Resume Section Detection**: Scans cleaned page lines to group text under common resume headings (`Education`, `Projects`, `Skills`, `Experience`, `Certifications`, `Achievements`, `Publications`, `Declaration`, `Summary`, `Professional Experience`, or `General`).
- **Overlapping Text Chunking**: Recursively splits long sections along paragraph, line, sentence, and word boundaries into chunks of up to 1,000 characters with up to 150 characters of trailing context carried into the next chunk.
- **Health Monitoring**: Exposes Spring Boot Actuator endpoints (`/actuator/health`).

---

## Tech Stack

### Backend (`backend/`)
- **Java**: 21
- **Framework**: Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`, `spring-boot-devtools`)
- **PDF Processing**: Apache PDFBox 3.0.6
- **Utilities**: Lombok
- **Build Tool**: Maven (with Maven Wrapper `mvnw` / `mvnw.cmd`)

### Frontend (`Frontend/`)
- **UI Library**: React 19 (`^19.3.1`), React DOM (`^19.3.1`)
- **Build Tool**: Vite (`^8.4.0`) with `@vitejs/plugin-react`
- **HTTP Client**: Axios (`^1.22.0`)
- **Linting**: ESLint (`^10.15.0`) with `eslint-plugin-react-hooks` and `eslint-plugin-react-refresh`

---

## Project Structure

```text
ResumeAnalyer/
├── Readme.Md                                      # Project documentation
├── HELP.md                                        # Spring Initializr reference links
├── .gitignore
├── backend/                                       # Spring Boot REST API
│   ├── pom.xml                                    # Maven configuration and dependencies
│   ├── mvnw / mvnw.cmd                            # Maven Wrapper scripts
│   └── src/
│       ├── main/
│       │   ├── java/com/demo/ResumeAnalyer/
│       │   │   ├── ResumeAnalyerApplication.java  # Spring Boot entry point
│       │   │   ├── Controller/
│       │   │   │   └── PdfController.java         # POST /api/pdf/extract endpoint
│       │   │   ├── dto/
│       │   │   │   ├── PdfResponse.java           # API response payload
│       │   │   │   ├── PageText.java              # Cleaned text per page
│       │   │   │   ├── DocumentSection.java       # Page-level detected section
│       │   │   │   └── TextChunk.java             # Sequential output chunk
│       │   │   └── service/
│       │   │       ├── PdfService.java            # Extraction service interface
│       │   │       ├── PdfServiceImpl.java        # Orchestrates extraction pipeline
│       │   │       ├── TextCleaningService.java   # Cleaning service interface
│       │   │       ├── TextCleaningServiceImpl.java
│       │   │       ├── DocumentStructureService.java
│       │   │       └── TextChunkingService.java
│       │   └── resources/
│       │       └── application.properties         # Server port (8096) & multipart limits
│       └── test/
│           └── java/com/demo/ResumeAnalyer/
│               └── ResumeAnalyerApplicationTests.java
└── Frontend/                                      # React + Vite web client
    ├── package.json                               # Dependencies and npm scripts
    ├── vite.config.js                             # Vite configuration
    ├── eslint.config.js                           # ESLint flat configuration
    ├── index.html                                 # Root HTML template
    └── src/
        ├── main.jsx                               # React DOM mount
        ├── App.jsx                                # Active PdfUpload UI component
        ├── App.css / index.css                    # Starter styling
        └── components/
            └── PdfUpload.jsx                      # Commented-out legacy component copy
```

---

## How It Works

### Backend Processing Pipeline

1. **Request Handling (`PdfController`)**
   - `POST /api/pdf/extract` accepts a `multipart/form-data` request with parameter `file` (`MultipartFile`).
   - Allows cross-origin requests from any origin via `@CrossOrigin("*")`.
   - Delegates processing to `PdfService.extractText(file)`.

2. **PDF Loading & Page Extraction (`PdfServiceImpl`)**
   - Rejects a `null` or empty file by throwing `IOException("No PDF file was uploaded")`.
   - Opens the PDF bytes using `Loader.loadPDF(file.getBytes())` in a try-with-resources block so the `PDDocument` is closed automatically.
   - Iterates from page `1` to `document.getNumberOfPages()` using `PDFTextStripper`, extracting each page individually, cleaning it via `TextCleaningService`, recording a `PageText(pageNumber, content)` object, and appending it to the full extracted text.

3. **Text Cleaning (`TextCleaningServiceImpl`)**
   - Returns `""` if the input text is `null` or blank.
   - Normalizes Unicode characters using `Normalizer.Form.NFKC`.
   - Standardizes line endings (`\r\n` and `\r` -> `\n`).
   - Removes control characters other than `\n` and `\t` (`[\p{Cc}&&[^\n\t]]`).
   - Trims trailing spaces/tabs per line and collapses repeated horizontal spaces/tabs (`[\t ]{2,}` -> `" "`).
   - Removes whitespace before punctuation (`,`, `.`, `;`, `:`), collapses repeated colons (`:{2,}` -> `":"`), limits consecutive blank lines to at most two newlines (`\n{3,}` -> `\n\n`), and trims leading/trailing whitespace.

4. **Section Detection (`DocumentStructureService`)**
   - Processes each `PageText` line by line, skipping blank lines, and initializes `currentSection` to `"General"`.
   - Normalizes each line by converting it to lowercase and stripping `:` characters, then checks whether it matches one of the 10 recognized headings:
     - `education`
     - `projects`
     - `skills`
     - `experience`
     - `certifications`
     - `achievements`
     - `publications`
     - `declaration`
     - `summary`
     - `professional experience`
   - When a recognized heading is encountered, any previously buffered content is saved as a `DocumentSection(pageNumber, currentSection, content)` and `currentSection` switches to the trimmed heading text. Remaining content is flushed at the end of each page.
   - Unrecognized headings or multi-word variants remain part of the active section's content.

5. **Chunk Creation (`TextChunkingService`)**
   - Iterates over each `DocumentSection` and recursively splits text larger than `CHUNK_SIZE` (`1000` characters) using separators in priority order:
     1. `"\n\n"` (paragraphs)
     2. `"\n"` (lines)
     3. `". "` (sentences)
     4. `" "` (words)
     5. Fixed 1,000-character slices (fallback)
   - Assembles split pieces into chunks up to `1000` characters, assigning a sequential `chunkId` (starting at `1`), `pageNumber`, `section`, and `content`.
   - When a chunk fills, carries up to `CHUNK_OVERLAP` (`150`) trailing characters (`Math.min(150, 1000 - piece.length())`) into the start of the next chunk to preserve context across boundaries.

6. **Response DTOs (`com.demo.ResumeAnalyer.dto`)**
   - `PdfResponse`: `fileName`, `totalPages`, `extractedText`, `chunks`
   - `PageText`: `pageNumber`, `content`
   - `DocumentSection`: `pageNumber`, `sectionName`, `content`
   - `TextChunk`: `chunkId`, `pageNumber`, `section`, `content`

### Frontend Behavior

- `Frontend/src/main.jsx` mounts `App` from `Frontend/src/App.jsx`.
- `Frontend/src/App.jsx` implements the `PdfUpload` component:
  - Renders a file input restricted to `.pdf,application/pdf` and an **Extract Text** button.
  - Sends a `FormData` payload (`file`) via `axios.post("http://localhost:8096/api/pdf/extract", formData)`.
  - Displays `result.fileName`, `result.totalPages`, and `result.extractedText` inside a read-only `<textarea>`.
  - Shows browser `alert(...)` dialogs if no file is selected or if the request fails.

---

## API Reference

### `POST /api/pdf/extract`

Extracts, cleans, segments, and chunks text from an uploaded PDF file.

- **Content-Type**: `multipart/form-data`
- **Form Field**: `file` (required, non-empty PDF file, max 20 MB)

**Example Request:**

```bash
curl -X POST http://localhost:8096/api/pdf/extract \
  -F "file=@resume.pdf"
```

**Example Response (`200 OK`):**

```json
{
  "fileName": "resume.pdf",
  "totalPages": 2,
  "extractedText": "Cleaned text from all pages...",
  "chunks": [
    {
      "chunkId": 1,
      "pageNumber": 1,
      "section": "Experience",
      "content": "Text belonging to this section..."
    }
  ]
}
```

### `GET /actuator/health`

Spring Boot Actuator health check endpoint:

```bash
curl http://localhost:8096/actuator/health
```

---

## Configuration

### Backend (`backend/src/main/resources/application.properties`)

```properties
spring.application.name=ResumeAnalyer
server.port=8096

#PdfBox Configuration
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=20MB
spring.servlet.multipart.max-request-size=20MB
```

### Frontend

- `Frontend/src/App.jsx` targets `http://localhost:8096/api/pdf/extract` directly. If you change `server.port` in `application.properties`, update the Axios URL in `Frontend/src/App.jsx` to match.

---

## Getting Started

### Prerequisites

- **Java 21** (JDK 21)
- **Node.js & npm** (for the React + Vite frontend)

### Run the Backend

From the `backend/` directory:

**Windows (PowerShell / CMD):**
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
cd backend
./mvnw spring-boot:run
```

The API will start on `http://localhost:8096`.

### Run the Frontend

In a separate terminal, from the `Frontend/` directory:

```bash
cd Frontend
npm install
npm run dev
```

Open the local Vite URL printed in the terminal (by default `http://localhost:5173`), select a PDF resume, and click **Extract Text**. Make sure the backend is running on port `8096` first.

### Tests, Build, and Linting

**Backend tests** (from `backend/`):
```powershell
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```
### Frontend

- `use npm-install before running frontend.

**Frontend production build & lint** (from `Frontend/`):
```bash
npm run build
npm run lint
npm run preview
```

---

## Current Limitations & Developer Notes

- **Chunks are not displayed in the UI**: The backend returns `chunks` in `PdfResponse`, while `Frontend/src/App.jsx` currently displays only `fileName`, `totalPages`, and `extractedText`.
- **No custom API error payload**: `PdfController` propagates exceptions directly (`throws Exception`), so empty files or malformed PDFs return Spring Boot's default error response rather than a custom JSON error structure.
- **No AI, scoring, or database integration yet**: `HELP.md` lists Spring Initializr reference links (Spring Data JPA, Security, Google GenAI, Flyway, PGvector, Testcontainers), but none of those dependencies are configured in `backend/pom.xml`.
- **Legacy / template artifacts**:
  - `Frontend/src/components/PdfUpload.jsx` holds a commented-out earlier version of `PdfUpload` pointing to port `8080` and is unused.
  - `Frontend/package.json` (`"name": "untitled3"`) and `Frontend/index.html` (`<title>untitled3</title>`) still retain default Vite starter names.
  - The root `.gitignore` includes lowercase `frontend/...` ignore rules, while the directory name is capitalized (`Frontend/`, which also contains `Frontend/.gitignore`).
