# ResumeAnalyer

A full-stack resume assessment application with a Spring Boot API (`backend/`) and a React + Vite frontend (`Frontend/`). Upload a PDF resume and add a job description to receive an AI-generated candidate profile, skill comparison, and interview recommendation. Assessment output is decision support for human review, not an automatic hiring decision.

## Features

- Upload a PDF resume and compare it with a job description.
- Extract and normalize PDF text page by page, detect common resume sections, and split long content into overlapping chunks.
- Use a two-stage Gemini workflow to build a structured profile and return job alignment, matched and missing skills, strengths, concerns, and an interview recommendation.
- Review a responsive, glassmorphic report with clear empty, loading, and error states.
- Check service health at `/actuator/health`.

## Tech Stack

| Area | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot, Apache PDFBox, Lombok, Maven |
| Frontend | React 19, React DOM, Vite, Axios |
| Frontend quality | ESLint, `eslint-plugin-react-hooks`, `eslint-plugin-react-refresh` |

## Project Structure

```text
ResumeAnalyer/
├── README.md
├── backend/                         # Spring Boot REST API
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/
│       ├── main/java/com/demo/ResumeAnalyer/
│       │   ├── Controller/          # PDF API endpoints
│       │   ├── dto/                 # Assessment and extraction response models
│       │   └── service/             # PDF, text, chunking, and Gemini services
│       └── main/resources/application.properties
└── Frontend/                        # React + Vite web client
    ├── package.json
    ├── index.html                   # App page metadata and title
    └── src/
        ├── main.jsx                 # React DOM mount
        ├── App.jsx                  # Upload, assessment, and report flow
        ├── App.css                  # Glass surfaces, layout, and responsive states
        ├── index.css                # Global reset, palette, and ambient background
        └── components/
            └── GlassCard.jsx        # Reusable semantic glass panel
```

## Frontend Design System

The interface uses a deep evergreen canvas with layered radial light, translucent green-tinted panels, blurred backdrops, fine highlights, and restrained shadows. Text and controls use high-contrast pale greens and warm whites. `Frontend/src/index.css` defines the global palette tokens (`--color-text`, `--color-text-soft`, `--color-accent`, and `--color-glass-border`); `Frontend/src/App.css` contains the component and responsive styles.

`GlassCard` provides a reusable glass panel while allowing a semantic element such as `form` to be selected. The frontend uses CSS and inline SVG decoration only; no new dependencies were added. It honors reduced-motion preferences and provides visible keyboard focus.

## How It Works

### Backend processing

1. `POST /api/pdf/extract` accepts a multipart PDF and extracts page text with PDFBox.
2. Text cleaning normalizes Unicode, line endings, whitespace, and punctuation.
3. Resume content is grouped under recognized headings and split into chunks of up to 1,000 characters with up to 150 characters of overlap.
4. `POST /api/pdf/assess` structures the resume with Gemini, then compares the profile with the supplied job description.
5. The response includes `fileName`, `resumeAnalysis`, and `jobMatchOpinion`.

### Frontend flow

The app posts the selected PDF and trimmed job description as multipart form data to `http://localhost:8096/api/pdf/assess`. The report presents the match score and recommendation, match evidence, and extracted candidate profile. The API URL is currently a constant in `Frontend/src/App.jsx`; change it there if the backend host or port changes.

## API Reference

### `POST /api/pdf/extract`

Accepts `multipart/form-data` with a required `file` field (PDF, up to 20 MB). Returns the original filename, page count, extracted text, and chunks.

```bash
curl -X POST http://localhost:8096/api/pdf/extract -F "file=@resume.pdf"
```

### `POST /api/pdf/assess`

Accepts `multipart/form-data` with a required `file` field and a required `jobDescription` field. Requires `GEMINI_API_KEY`; `GEMINI_MODEL` is optional.

```bash
curl -X POST http://localhost:8096/api/pdf/assess \
  -F "file=@resume.pdf" \
  -F "jobDescription=Java engineer with Spring experience"
```

The response contains a `resumeAnalysis` profile and `jobMatchOpinion` with a score, evidence, and interview recommendation.

### `GET /actuator/health`

```bash
curl http://localhost:8096/actuator/health
```

## Configuration

The backend listens on port `8096` by default and limits uploaded files and requests to 20 MB. Configure the Gemini key through the backend process environment; do not commit secrets.

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `GEMINI_API_KEY` | For assessment | — | Gemini API credential |
| `GEMINI_MODEL` | No | `gemini-3.5-flash-lite` | Gemini model used by the assessment service |

## Getting Started

### Prerequisites

- JDK 21
- Node.js and npm
- A Gemini API key to use resume assessment

### Run the backend

From the repository root, open a terminal:

**Windows PowerShell**

```powershell
cd backend
$env:GEMINI_API_KEY="your-gemini-api-key"
# Optional:
$env:GEMINI_MODEL="gemini-3.5-flash-lite"
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
cd backend
export GEMINI_API_KEY="your-gemini-api-key"
./mvnw spring-boot:run
```

The API starts at `http://localhost:8096`.

### Run the frontend

In another terminal:

```bash
cd Frontend
npm install
npm run dev
```

Open the Vite URL printed in the terminal (usually `http://localhost:5173`). Select a PDF, paste the job description, and choose **Assess candidate**.

### Build, lint, and test

From `Frontend/`:

```bash
npm run build
npm run lint
npm run preview
```

From `backend/`, run backend tests with `.\mvnw.cmd test` on Windows or `./mvnw test` on macOS/Linux.

## Recent Frontend Improvements

### Glassmorphism and visual design

- Replaced the light, opaque starter styling with a deep evergreen gradient canvas and soft radial ambient glows.
- Added translucent, blurred glass panels with hairline borders, inner highlights, layered shadows, and consistent rounded surfaces.
- Established reusable global color tokens and a cohesive palette with high-contrast text, muted supporting copy, and green accent states.
- Added subtle lift and border-brightening interactions, clear focus indicators, a match-score ring, and reduced-motion support.
- Updated the document title, description, and browser theme color to match the redesigned interface.

### Components and structure

- Added `src/components/GlassCard.jsx`, a small reusable panel component that supports semantic elements, including the assessment form.
- Reworked `src/App.jsx` into clear upload, loading, empty, result, and profile areas; retained the existing Axios assessment endpoint and response fields.
- Added reusable list rendering for match evidence and profile details, including experience and education.
- Kept the existing commented `src/components/PdfUpload.jsx` legacy copy untouched; it remains unused.

### UX, state, and accessibility

- Added a custom, keyboard-accessible PDF picker with drag-and-drop support, selected filename, and a clear 20 MB size hint.
- Added client-side checks for a selected `.pdf`, the 20 MB limit, and a non-empty job description.
- Added a user-facing error for incomplete assessment responses and surfaced backend error messages when available.
- Validation and request errors are cleared when the user changes the file or job description.
- Added a disabled submitting state with a spinner, a live loading state with skeleton placeholders, and an informative pre-assessment empty state.
- Added explicit empty messages for missing assessment evidence, extracted profile details, experience, and education.
- Added accessible labels and descriptions, alert and live-region semantics, match-score text, and strong keyboard focus styling.
- Improved responsive layouts for narrow screens and prevented long result titles or filenames from disrupting card layouts.
- Kept the human-review disclaimer visible, used the existing ResumeAnalyer project identity, and preserved the assessment behavior without adding dependencies.

## Limitations and Notes

- The frontend currently uses the fixed API URL `http://localhost:8096/api/pdf/assess`; update `API_URL` in `Frontend/src/App.jsx` when deploying to another host.
- Assessment requires a valid Gemini API key and a running backend. Backend error details depend on the response returned by the API.
- Assessment output is generated guidance and may be incomplete or incorrect; a person must review the resume and evidence.
- The application does not currently persist uploaded resumes or assessment reports.
