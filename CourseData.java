package com.coventry.scraper;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data model representing a single course record.
 * Matches the required schema from the assignment specification.
 */
public class CourseData {

    @JsonProperty("program_course_name")
    private String programCourseName = "NA";

    @JsonProperty("university_name")
    private String universityName = "Coventry University";

    @JsonProperty("course_website_url")
    private String courseWebsiteUrl = "NA";

    @JsonProperty("campus")
    private String campus = "NA";

    @JsonProperty("country")
    private String country = "United Kingdom";

    @JsonProperty("address")
    private String address = "Priory Street, Coventry, CV1 5FB, United Kingdom";

    @JsonProperty("study_level")
    private String studyLevel = "NA";

    @JsonProperty("course_duration")
    private String courseDuration = "NA";

    @JsonProperty("all_intakes_available")
    private String allIntakesAvailable = "NA";

    @JsonProperty("mandatory_documents_required")
    private String mandatoryDocumentsRequired = "NA";

    @JsonProperty("yearly_tuition_fee")
    private String yearlyTuitionFee = "NA";

    @JsonProperty("scholarship_availability")
    private String scholarshipAvailability = "NA";

    @JsonProperty("gre_gmat_mandatory_min_score")
    private String greGmatMandatoryMinScore = "NA";

    @JsonProperty("indian_regional_institution_restrictions")
    private String indianRegionalInstitutionRestrictions = "NA";

    @JsonProperty("class_12_boards_accepted")
    private String class12BoardsAccepted = "NA";

    @JsonProperty("gap_year_max_accepted")
    private String gapYearMaxAccepted = "NA";

    @JsonProperty("min_duolingo")
    private String minDuolingo = "NA";

    @JsonProperty("english_waiver_class12")
    private String englishWaiverClass12 = "NA";

    @JsonProperty("english_waiver_moi")
    private String englishWaiverMoi = "NA";

    @JsonProperty("min_ielts")
    private String minIelts = "NA";

    @JsonProperty("kaplan_test_of_english")
    private String kaplanTestOfEnglish = "NA";

    @JsonProperty("min_pte")
    private String minPte = "NA";

    @JsonProperty("min_toefl")
    private String minToefl = "NA";

    @JsonProperty("ug_academic_min_gpa")
    private String ugAcademicMinGpa = "NA";

    @JsonProperty("twelfth_pass_min_cgpa")
    private String twelfthPassMinCgpa = "NA";

    @JsonProperty("mandatory_work_exp")
    private String mandatoryWorkExp = "NA";

    @JsonProperty("max_backlogs")
    private String maxBacklogs = "NA";

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getProgramCourseName() { return programCourseName; }
    public String getUniversityName() { return universityName; }
    public String getCourseWebsiteUrl() { return courseWebsiteUrl; }
    public String getCampus() { return campus; }
    public String getCountry() { return country; }
    public String getAddress() { return address; }
    public String getStudyLevel() { return studyLevel; }
    public String getCourseDuration() { return courseDuration; }
    public String getAllIntakesAvailable() { return allIntakesAvailable; }
    public String getMandatoryDocumentsRequired() { return mandatoryDocumentsRequired; }
    public String getYearlyTuitionFee() { return yearlyTuitionFee; }
    public String getScholarshipAvailability() { return scholarshipAvailability; }
    public String getGreGmatMandatoryMinScore() { return greGmatMandatoryMinScore; }
    public String getIndianRegionalInstitutionRestrictions() { return indianRegionalInstitutionRestrictions; }
    public String getClass12BoardsAccepted() { return class12BoardsAccepted; }
    public String getGapYearMaxAccepted() { return gapYearMaxAccepted; }
    public String getMinDuolingo() { return minDuolingo; }
    public String getEnglishWaiverClass12() { return englishWaiverClass12; }
    public String getEnglishWaiverMoi() { return englishWaiverMoi; }
    public String getMinIelts() { return minIelts; }
    public String getKaplanTestOfEnglish() { return kaplanTestOfEnglish; }
    public String getMinPte() { return minPte; }
    public String getMinToefl() { return minToefl; }
    public String getUgAcademicMinGpa() { return ugAcademicMinGpa; }
    public String getTwelfthPassMinCgpa() { return twelfthPassMinCgpa; }
    public String getMandatoryWorkExp() { return mandatoryWorkExp; }
    public String getMaxBacklogs() { return maxBacklogs; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setProgramCourseName(String v) { this.programCourseName = clean(v); }
    public void setUniversityName(String v) { this.universityName = clean(v); }
    public void setCourseWebsiteUrl(String v) { this.courseWebsiteUrl = clean(v); }
    public void setCampus(String v) { this.campus = clean(v); }
    public void setCountry(String v) { this.country = clean(v); }
    public void setAddress(String v) { this.address = clean(v); }
    public void setStudyLevel(String v) { this.studyLevel = clean(v); }
    public void setCourseDuration(String v) { this.courseDuration = clean(v); }
    public void setAllIntakesAvailable(String v) { this.allIntakesAvailable = clean(v); }
    public void setMandatoryDocumentsRequired(String v) { this.mandatoryDocumentsRequired = clean(v); }
    public void setYearlyTuitionFee(String v) { this.yearlyTuitionFee = clean(v); }
    public void setScholarshipAvailability(String v) { this.scholarshipAvailability = clean(v); }
    public void setGreGmatMandatoryMinScore(String v) { this.greGmatMandatoryMinScore = clean(v); }
    public void setIndianRegionalInstitutionRestrictions(String v) { this.indianRegionalInstitutionRestrictions = clean(v); }
    public void setClass12BoardsAccepted(String v) { this.class12BoardsAccepted = clean(v); }
    public void setGapYearMaxAccepted(String v) { this.gapYearMaxAccepted = clean(v); }
    public void setMinDuolingo(String v) { this.minDuolingo = clean(v); }
    public void setEnglishWaiverClass12(String v) { this.englishWaiverClass12 = clean(v); }
    public void setEnglishWaiverMoi(String v) { this.englishWaiverMoi = clean(v); }
    public void setMinIelts(String v) { this.minIelts = clean(v); }
    public void setKaplanTestOfEnglish(String v) { this.kaplanTestOfEnglish = clean(v); }
    public void setMinPte(String v) { this.minPte = clean(v); }
    public void setMinToefl(String v) { this.minToefl = clean(v); }
    public void setUgAcademicMinGpa(String v) { this.ugAcademicMinGpa = clean(v); }
    public void setTwelfthPassMinCgpa(String v) { this.twelfthPassMinCgpa = clean(v); }
    public void setMandatoryWorkExp(String v) { this.mandatoryWorkExp = clean(v); }
    public void setMaxBacklogs(String v) { this.maxBacklogs = clean(v); }

    /** Null-safe trim; returns "NA" for blank/null values. */
    private String clean(String value) {
        if (value == null || value.trim().isEmpty()) return "NA";
        return value.trim();
    }
}
