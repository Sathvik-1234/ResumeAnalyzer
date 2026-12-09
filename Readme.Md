# ResumeAnalyzer

A Spring Boot REST API that reads a PDF resume and returns its extracted text, detected sections, and smaller overlapping text chunks. It prepares resume content for downstream processing; it does not currently score resumes, compare them with job descriptions, or call an AI service.

## What it does

1. Accepts a PDF as a multipart file upload.
2. Extracts text one page at a time with Apache PDFBox.
3. Normalizes Unicode and cleans common whitespace and control-character noise.
4. Detects a small set of common resume headings and groups following text under them.
5. Splits section text into chunks of up to 1,000 characters, carrying up to 150 characters of context between chunks.
6. Returns the filename, page count, cleaned full text, and chunks as JSON.

## API

### `POST /api/pdf/extract`

Send a `multipart/form-data` request with a `file` field containing the PDF. For example:

```bash
curl -X POST http://localhost:8096/api/pdf/extract \
  -F "file=@resume.pdf"
```

The JSON response has this shape:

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

`file` must not be empty. Uploads are limited to 20 MB by the multipart settings. The endpoint allows cross-origin requests from any origin. PDF parsing and other request errors are not currently converted into a custom API error format.

### `GET /actuator/health`

Spring Boot Actuator's health endpoint, useful for checking whether the application is running.

## How the functions work

### Application startup

- `ResumeAnalyerApplication.main(args)` starts the Spring Boot application and its embedded web server.

### Request handling and PDF extraction

- `PdfController.PdfController(pdfService)` receives the PDF service through constructor injection.
- `PdfController.extractText(file)` handles `POST /api/pdf/extract`, binds the multipart field named `file`, and delegates processing to the service.
- `PdfService.extractText(file)` defines the extraction service contract.
- `PdfServiceImpl.PdfServiceImpl(cleaningService, structureService, chunkingService)` receives the three processing services it needs.
- `PdfServiceImpl.extractText(file)` rejects a missing or empty upload; opens the PDF; loops through its pages; extracts and cleans each page; builds page records and full text; identifies sections; creates chunks; then returns a `PdfResponse`. PDFBox's document is closed automatically after processing.

### Text cleanup

- `TextCleaningService.cleanText(text)` defines the cleanup contract.
- `TextCleaningServiceImpl.cleanText(text)` returns an empty string for null or blank text. Otherwise it normalizes Unicode using NFKC, standardizes line endings, removes control characters other than newlines and tabs, trims trailing whitespace, collapses repeated spaces, removes spaces before common punctuation, reduces duplicate colons and excessive blank lines, and trims the result.

### Section detection

- `DocumentStructureService.identifySections(pages)` scans each page line by line. It ignores blank lines, compares lower-case headings after removing colons against its recognized list (`education`, `projects`, `skills`, `experience`, `certifications`, `achievements`, `publications`, `declaration`, `summary`, `professional experience`), and assigns subsequent text to that heading. Text before a recognized heading is labeled `General`. Each returned section records its page number, heading, and content. Unrecognized heading variants remain part of the current section.

### Chunk creation

- `TextChunkingService.createChunks(sections)` processes each section separately, splits long text using paragraph, line, sentence, and space boundaries in that order, and assembles chunks up to 1,000 characters. When a chunk fills, it carries up to 150 trailing characters into the next chunk. Each chunk receives a sequential ID, its source page and section, and its text.
- `TextChunkingService.splitRecursively(text, separatorIndex, result)` is the helper that tries each separator in order; if none can split the text, it falls back to fixed-size character slices.

### Response data

- `PdfResponse` holds the upload filename, total page count, complete cleaned text, and chunk list; its getters expose those properties for JSON serialization.
- `PageText` holds one page number and its cleaned text; Lombok generates its getters and setters.
- `DocumentSection` holds a page number, section name, and section text; Lombok generates its getters and setters.
- `TextChunk` holds a sequential chunk ID, source page, section name, and chunk text; Lombok generates its getters and setters.

## Configuration and running

- `src/main/resources/application.properties` sets the application name, port (`8096`), multipart upload support, and 20 MB file/request limits.
- `pom.xml` configures Java 21, Spring Boot, PDFBox, Actuator, validation, MVC, and test dependencies.

Run the application and tests from the project root:

```bash
./mvnw spring-boot:run
./mvnw test
```
### Frontend

- `use npm-install before running frontend.

On Windows, use `mvnw.cmd` instead of `./mvnw`.
