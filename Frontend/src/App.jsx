import { useState } from "react";
import axios from "axios";
import GlassCard from "./components/GlassCard.jsx";
import "./App.css";

const API_URL = "http://localhost:8096/api/pdf/assess";
const MAX_FILE_SIZE = 20 * 1024 * 1024;
const DEFAULT_ERROR =
  "We couldn't complete the assessment. Check that the backend is running and Gemini is configured, then try again.";

function ListSection({ title, items, emptyMessage }) {
  return (
    <section className="result-section">
      <h3>{title}</h3>
      {items?.length ? (
        <ul>
          {items.map((item, index) => (
            <li key={`${title}-${index}`}>{item}</li>
          ))}
        </ul>
      ) : (
        <p className="muted">{emptyMessage}</p>
      )}
    </section>
  );
}

function LoadingState() {
  return (
    <GlassCard className="loading-card">
      <div className="loading-heading">
        <span className="spinner" aria-hidden="true" />
        <div>
          <p className="eyebrow">IN PROGRESS</p>
          <h2>Reading the evidence</h2>
          <p className="muted">Building a profile and comparing it with the role.</p>
        </div>
      </div>
      <div className="skeleton skeleton-wide" aria-hidden="true" />
      <div className="skeleton skeleton-short" aria-hidden="true" />
      <div className="skeleton-grid" aria-hidden="true">
        <div className="skeleton" />
        <div className="skeleton" />
      </div>
    </GlassCard>
  );
}

function EmptyState() {
  return (
    <GlassCard className="empty-state">
      <span className="empty-icon" aria-hidden="true">✦</span>
      <p className="eyebrow">YOUR REVIEW, WITH CONTEXT</p>
      <h2>Good decisions start with evidence.</h2>
      <p className="muted">
        Add a resume and the role description to see relevant experience, skill
        matches, and areas that deserve a closer look.
      </p>
    </GlassCard>
  );
}

function getRequestError(error) {
  const serverMessage = error.response?.data?.message;
  return typeof serverMessage === "string" && serverMessage.trim()
    ? serverMessage
    : DEFAULT_ERROR;
}

function App() {
  const [file, setFile] = useState(null);
  const [jobDescription, setJobDescription] = useState("");
  const [assessment, setAssessment] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [isDragging, setIsDragging] = useState(false);

  const handleFileChange = (event) => {
    setFile(event.target.files?.[0] ?? null);
    setError("");
  };

  const handleFileDrop = (event) => {
    event.preventDefault();
    setIsDragging(false);
    setFile(event.dataTransfer.files?.[0] ?? null);
    setError("");
  };

  const assessResume = async (event) => {
    event.preventDefault();
    setError("");
    setAssessment(null);

    if (!file) {
      setError("Choose a PDF resume to continue.");
      return;
    }
    if (!file.name.toLowerCase().endsWith(".pdf")) {
      setError("That file doesn't look like a PDF. Choose a .pdf file to continue.");
      return;
    }
    if (file.size > MAX_FILE_SIZE) {
      setError("This PDF is larger than 20 MB. Choose a smaller file to continue.");
      return;
    }
    if (!jobDescription.trim()) {
      setError("Paste the job description to continue.");
      return;
    }

    const formData = new FormData();
    formData.append("file", file);
    formData.append("jobDescription", jobDescription.trim());

    setLoading(true);
    try {
      const response = await axios.post(API_URL, formData);
      if (!response.data?.resumeAnalysis || !response.data?.jobMatchOpinion) {
        setError("The assessment response was incomplete. Please try again.");
        return;
      }
      setAssessment(response.data);
    } catch (requestError) {
      setError(getRequestError(requestError));
    } finally {
      setLoading(false);
    }
  };

  const resume = assessment?.resumeAnalysis;
  const match = assessment?.jobMatchOpinion;
  const score = Math.max(0, Math.min(100, Number(match?.matchScore) || 0));
  const recommendation = match?.interviewRecommendation || "REVIEW";
  const recommendationClass = recommendation.toLowerCase().replace(/[^a-z]+/g, "-");

  return (
    <main className="app-shell">
      <header className="topbar">
        <div className="brand" aria-label="ResumeAnalyer">
          <span className="brand-mark" aria-hidden="true">R</span>
          <span>ResumeAnalyer<span className="brand-period">.</span></span>
        </div>
        <span className="topbar-note"><span className="status-dot" /> Evidence-led review</span>
      </header>

      <section className="hero" aria-labelledby="page-title">
        <p className="eyebrow"><span className="eyebrow-line" /> A clearer view of every candidate</p>
        <h1 id="page-title">Find the fit.<br /><span>See the evidence.</span></h1>
        <p className="hero-copy">
          Turn a resume and a role description into a structured, job-specific
          assessment—with the details that matter kept in view.
        </p>
      </section>

      <GlassCard as="form" className="assessment-form" onSubmit={assessResume} noValidate>
        <div className="form-heading">
          <div>
            <span className="step-label">01 <span>·</span> Candidate brief</span>
            <h2>Start your review</h2>
          </div>
          <span className="private-note"><span aria-hidden="true">◈</span> Private by design</span>
        </div>

        <div className="form-fields">
          <div className="field-group">
            <label className="field-label" htmlFor="resume">Resume PDF</label>
            <label
              className={`file-picker${isDragging ? " is-dragging" : ""}`}
              htmlFor="resume"
              onDragOver={(event) => {
                event.preventDefault();
                setIsDragging(true);
              }}
              onDragLeave={() => setIsDragging(false)}
              onDrop={handleFileDrop}
            >
              <input
                id="resume"
                type="file"
                accept=".pdf,application/pdf"
                aria-describedby="resume-hint"
                onChange={handleFileChange}
              />
              <span className="upload-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none">
                  <path d="M12 16V4m0 0L7.5 8.5M12 4l4.5 4.5M5 15.5v3A1.5 1.5 0 0 0 6.5 20h11a1.5 1.5 0 0 0 1.5-1.5v-3" />
                </svg>
              </span>
              <span className="file-picker-copy">
                <strong>{file ? "Change your resume" : "Choose a resume"}</strong>
                <span>{file ? file.name : "Drop a PDF here or browse files"}</span>
              </span>
              <span className="browse-label">Browse</span>
            </label>
            <p className="field-hint" id="resume-hint">PDF format · Up to 20 MB</p>
          </div>

          <div className="field-group">
            <label className="field-label" htmlFor="job-description">Job description</label>
            <textarea
              id="job-description"
              rows="6"
              placeholder="Paste the role, responsibilities, and requirements..."
              value={jobDescription}
              onChange={(event) => {
                setJobDescription(event.target.value);
                setError("");
              }}
              aria-describedby="job-description-hint"
            />
            <p className="field-hint" id="job-description-hint">
              Include the key skills and experience for a more useful comparison.
            </p>
          </div>
        </div>

        {error && <p className="error-message" role="alert">{error}</p>}

        <div className="form-footer">
          <p className="disclaimer">
            AI guidance supports human review; it should not make hiring decisions.
          </p>
          <button type="submit" disabled={loading}>
            {loading ? (
              <>
                <span className="button-spinner" aria-hidden="true" />
                Reviewing
              </>
            ) : (
              <>
                Assess candidate
                <span aria-hidden="true">↗</span>
              </>
            )}
          </button>
        </div>
      </GlassCard>

      <section className="results" aria-label="Candidate assessment" aria-live="polite" aria-busy={loading}>
        {loading && <LoadingState />}
        {!loading && !assessment && !error && <EmptyState />}

        {!loading && assessment && (
          <div className="assessment-results">
            <div className="results-heading">
              <div>
                <p className="eyebrow"><span className="eyebrow-line" /> Assessment report</p>
                <h2>{assessment.fileName || "Candidate resume"}</h2>
              </div>
              <span className={`recommendation recommendation-${recommendationClass}`}>
                <span className="recommendation-dot" aria-hidden="true" />
                {recommendation.replaceAll("_", " ")}
              </span>
            </div>

            <GlassCard className="match-card">
              <div className="score-ring" style={{ "--score": `${score}%` }} role="img" aria-label={`Match score: ${score} out of 100`}>
                <div className="score-inner">
                  <span className="score">{score}</span>
                  <span className="score-total">/ 100</span>
                </div>
              </div>
              <div className="match-copy">
                <p className="step-label">ROLE ALIGNMENT</p>
                <h3>Job match</h3>
                <p>{match.overallAssessment || "No overall assessment was provided."}</p>
                <p className="muted">{match.interviewRationale || "No interview rationale was provided."}</p>
              </div>
              <div className="match-accent" aria-hidden="true">✦</div>
            </GlassCard>

            <div className="result-grid">
              <ListSection title="Matching skills" items={match.matchedSkills} emptyMessage="No direct matches were identified." />
              <ListSection title="Skills not evidenced" items={match.missingSkills} emptyMessage="No key skill gaps were identified." />
              <ListSection title="Strengths" items={match.strengths} emptyMessage="No additional strengths were listed." />
              <ListSection title="Points to review" items={match.concerns} emptyMessage="No concerns were listed." />
            </div>

            <GlassCard className="profile-card">
              <div className="profile-heading">
                <div>
                  <p className="eyebrow"><span className="eyebrow-line" /> Resume profile</p>
                  <h2>{resume.candidateName || "Candidate"}</h2>
                </div>
                <span className="profile-mark" aria-hidden="true">C</span>
              </div>
              <p className="professional-summary">
                {resume.professionalSummary || "No professional summary was extracted from this resume."}
              </p>
              <div className="profile-grid">
                <ListSection title="Skills identified" items={resume.skills} emptyMessage="No skills were extracted." />
                <ListSection title="Certifications" items={resume.certifications} emptyMessage="No certifications were listed." />
                <ListSection title="Projects" items={resume.projects} emptyMessage="No projects were listed." />
                <section className="result-section">
                  <h3>Experience</h3>
                  {resume.workExperience?.length ? resume.workExperience.map((role, index) => (
                    <article className="experience" key={`${role.company || role.title || "role"}-${index}`}>
                      <h4>{role.title || "Role"}{role.company ? ` · ${role.company}` : ""}</h4>
                      {role.duration && <p className="muted">{role.duration}</p>}
                      {role.highlights?.length > 0 && (
                        <ul>{role.highlights.map((highlight, itemIndex) => <li key={itemIndex}>{highlight}</li>)}</ul>
                      )}
                    </article>
                  )) : <p className="muted">No experience details were extracted.</p>}
                </section>
                <section className="result-section">
                  <h3>Education</h3>
                  {resume.education?.length ? (
                    <ul>{resume.education.map((item, index) => (
                      <li key={`${item.institution || item.qualification || "education"}-${index}`}>
                        {[item.qualification, item.institution, item.year].filter(Boolean).join(" · ")}
                      </li>
                    ))}</ul>
                  ) : <p className="muted">No education details were extracted.</p>}
                </section>
              </div>
            </GlassCard>
          </div>
        )}
      </section>

      <footer className="page-footer">
        <span>ResumeAnalyer <span className="brand-period">·</span> Candidate assessment</span>
        <span>Human judgment always comes first</span>
      </footer>
    </main>
  );
}

export default App;
