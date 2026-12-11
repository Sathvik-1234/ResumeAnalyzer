package com.demo.ResumeAnalyer.dto;

import java.util.ArrayList;
import java.util.List;

public class JobMatchOpinion {

    private int matchScore;
    private String overallAssessment;
    private String interviewRecommendation;
    private String interviewRationale;
    private List<String> matchedSkills = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();
    private List<String> strengths = new ArrayList<>();
    private List<String> concerns = new ArrayList<>();

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = matchScore;
    }

    public String getOverallAssessment() {
        return overallAssessment;
    }

    public void setOverallAssessment(String overallAssessment) {
        this.overallAssessment = overallAssessment;
    }

    public String getInterviewRecommendation() {
        return interviewRecommendation;
    }

    public void setInterviewRecommendation(String interviewRecommendation) {
        this.interviewRecommendation = interviewRecommendation;
    }

    public String getInterviewRationale() {
        return interviewRationale;
    }

    public void setInterviewRationale(String interviewRationale) {
        this.interviewRationale = interviewRationale;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<String> getStrengths() {
        return strengths;
    }

    public void setStrengths(List<String> strengths) {
        this.strengths = strengths;
    }

    public List<String> getConcerns() {
        return concerns;
    }

    public void setConcerns(List<String> concerns) {
        this.concerns = concerns;
    }
}
