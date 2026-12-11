import { useState } from "react";
import axios from "axios";
import "./App.css";

const API_URL = "http://localhost:8096/api/pdf/assess";

function ListSection({ title, items, emptyMessage }) {
  if (!items?.length) {
    return (
      <section className="result-section">
        <h3>{title}</h3>
        <p className="muted">{emptyMessage}</p>
      </section>
    );
  }

  return (
    <section className="result-section">
      <h3>{title}</h3>
      <ul>{items.map((item, index) => <li key={`${title}-${index}`}>{item}</li>)}</ul>
    </section>
  );
}

function App() {
  const [file, setFile] = useState(null);
  const [jobDescription, setJobDescription] = useState("");
  const [assessment, setAssessment] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const assessResume = async (event) => {
    event.preventDefault();
    setError("");
    setAssessment(null);

    if (!file) {
      setError("Choose a PDF resume to continue.");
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
      setAssessment(response.data);
    } catch (requestError) {
      setError(
        requestError.response?.data?.message
          ?? "Assessment failed. Check the backend and Gemini API configuration, then try again.",
      );
    } finally {
      setLoading(false);
    }
  };

  const resume = assessment?.resumeAnalysis;
  const match = assessment?.jobMatchOpinion;

  return (
    <main className="app-shell">
      <header className="hero">
        <p className="eyebrow">RESUME REVIEW</p>
        <h1>Find the fit, with evidence.</h1>
        <p className="hero-copy">
          Get a structured resume summary and a job-specific assessment. The AI highlights
          supporting skills, gaps, and an interview recommendation for human review.
        </p>
      </header>

      <form className="assessment-form" onSubmit={assessResume}>
        <label className="field-label" htmlFor="resume">Resume PDF</label>
        <input
          id="resume"
          type="file"
          accept=".pdf,application/pdf"
          onChange={(event) => setFile(event.target.files?.[0] ?? null)}
        />
        {file && <p className="file-name">Selected: {file.name}</p>}

        <label className="field-label" htmlFor="job-description">Job description</label>
        <textarea
          id="job-description"
          rows="8"
          placeholder="Paste the role requirements and responsibilities..."
          value={jobDescription}
          onChange={(event) => setJobDescription(event.target.value)}
        />

        {error && <p className="error-message" role="alert">{error}</p>}
        <button type="submit" disabled={loading}>
          {loading ? "Reviewing resume..." : "Assess candidate"}
        </button>
        <p className="disclaimer">
          AI-generated guidance is decision support, not a hiring decision. Review the resume
          and evidence yourself.
        </p>
      </form>

      {assessment && (
        <div className="results">
          <div className="results-heading">
            <div>
              <p className="eyebrow">ASSESSMENT</p>
              <h2>{assessment.fileName || "Candidate resume"}</h2>
            </div>
            <span className={`recommendation recommendation-${match.interviewRecommendation?.toLowerCase()}`}>
              {match.interviewRecommendation?.replaceAll("_", " ") || "REVIEW"}
            </span>
          </div>

          <section className="match-card">
            <div className="score">{match.matchScore}<span>/100</span></div>
            <div>
              <h3>Job match</h3>
              <p>{match.overallAssessment}</p>
              <p className="muted">{match.interviewRationale}</p>
            </div>
          </section>

          <div className="result-grid">
            <ListSection title="Matching skills" items={match.matchedSkills} emptyMessage="No direct matches were identified." />
            <ListSection title="Skills not evidenced" items={match.missingSkills} emptyMessage="No key skill gaps were identified." />
            <ListSection title="Strengths" items={match.strengths} emptyMessage="No additional strengths were listed." />
            <ListSection title="Points to review" items={match.concerns} emptyMessage="No concerns were listed." />
          </div>

          <section className="profile-card">
            <p className="eyebrow">RESUME PROFILE</p>
            <h2>{resume.candidateName || "Candidate"}</h2>
            <p>{resume.professionalSummary}</p>
            <ListSection title="Skills identified in resume" items={resume.skills} emptyMessage="No skills were extracted." />
            <ListSection title="Certifications" items={resume.certifications} emptyMessage="No certifications were listed." />
            <ListSection title="Projects" items={resume.projects} emptyMessage="No projects were listed." />
            {resume.workExperience?.length > 0 && (
              <section className="result-section">
                <h3>Experience</h3>
                {resume.workExperience.map((role, index) => (
                  <article className="experience" key={`${role.company}-${index}`}>
                    <h4>{role.title || "Role"}{role.company ? ` · ${role.company}` : ""}</h4>
                    {role.duration && <p className="muted">{role.duration}</p>}
                    <ul>{role.highlights?.map((highlight, itemIndex) => <li key={itemIndex}>{highlight}</li>)}</ul>
                  </article>
                ))}
              </section>
            )}
            {resume.education?.length > 0 && (
              <section className="result-section">
                <h3>Education</h3>
                <ul>
                  {resume.education.map((item, index) => (
                    <li key={`${item.institution}-${index}`}>
                      {[item.qualification, item.institution, item.year].filter(Boolean).join(" · ")}
                    </li>
                  ))}
                </ul>
              </section>
            )}
          </section>
        </div>
      )}
    </main>
  );
}

export default App;
