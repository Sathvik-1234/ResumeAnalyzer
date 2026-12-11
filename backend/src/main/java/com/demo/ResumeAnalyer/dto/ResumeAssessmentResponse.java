package com.demo.ResumeAnalyer.dto;

public class ResumeAssessmentResponse {

    private String fileName;
    private ResumeAnalysis resumeAnalysis;
    private JobMatchOpinion jobMatchOpinion;

    public ResumeAssessmentResponse(
            String fileName,
            ResumeAnalysis resumeAnalysis,
            JobMatchOpinion jobMatchOpinion) {
        this.fileName = fileName;
        this.resumeAnalysis = resumeAnalysis;
        this.jobMatchOpinion = jobMatchOpinion;
    }

    public String getFileName() {
        return fileName;
    }

    public ResumeAnalysis getResumeAnalysis() {
        return resumeAnalysis;
    }

    public JobMatchOpinion getJobMatchOpinion() {
        return jobMatchOpinion;
    }
}
