package com.coventry.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts structured course data from an individual Coventry University course page.
 * All data is sourced exclusively from official coventry.ac.uk pages.
 */
public class CourseExtractor {

    private static final Logger LOGGER = Logger.getLogger(CourseExtractor.class.getName());
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final String USER_AGENT =
        "Mozilla/5.0 (compatible; CoventryCourseScraper/1.0)";

    // ── Regex patterns ────────────────────────────────────────────────────────

    private static final Pattern DURATION_PATTERN =
        Pattern.compile("(\\d+)\\s*year[s]?\\s*(full[- ]time|part[- ]time|sandwich)?",
                        Pattern.CASE_INSENSITIVE);

    private static final Pattern IELTS_PATTERN =
        Pattern.compile("IELTS[:\\s]+(\\d+\\.?\\d*)\\s*overall",
                        Pattern.CASE_INSENSITIVE);

    private static final Pattern PTE_PATTERN =
        Pattern.compile("PTE[:\\s]+(\\d+)", Pattern.CASE_INSENSITIVE);

    private static final Pattern TOEFL_PATTERN =
        Pattern.compile("TOEFL[:\\s]+(\\d+)", Pattern.CASE_INSENSITIVE);

    private static final Pattern DUOLINGO_PATTERN =
        Pattern.compile("Duolingo[:\\s]+(\\d+)", Pattern.CASE_INSENSITIVE);

    private static final Pattern TUITION_PATTERN =
        Pattern.compile("£([\\d,]+)\\s*(?:per year|a year|per annum)?",
                        Pattern.CASE_INSENSITIVE);

    private static final Pattern INTAKE_PATTERN =
        Pattern.compile("(January|February|March|April|May|June|July|August|September|October|November|December)\\s+\\d{4}",
                        Pattern.CASE_INSENSITIVE);

    /**
     * Fetches and parses a single course page, returning a populated {@link CourseData} object.
     *
     * @param url the official course page URL
     * @return populated CourseData, or null if the page could not be fetched
     */
    public CourseData extractCourseData(String url) {
        Document doc;
        try {
            doc = Jsoup.connect(url)
                .userAgent(USER_AGENT)
                .timeout(CONNECT_TIMEOUT_MS)
                .followRedirects(true)
                .get();
        } catch (IOException e) {
            LOGGER.warning("Failed to fetch " + url + ": " + e.getMessage());
            return null;
        }

        CourseData data = new CourseData();
        String pageText = doc.body() != null ? doc.body().text() : "";

        data.setCourseWebsiteUrl(url);
        data.setUniversityName("Coventry University");
        data.setCountry("United Kingdom");
        data.setAddress("Priory Street, Coventry, CV1 5FB, United Kingdom");

        extractCourseName(doc, data);
        extractStudyLevel(doc, pageText, data);
        extractCampus(doc, pageText, data);
        extractDuration(pageText, data);
        extractIntakes(pageText, data);
        extractTuitionFee(doc, pageText, data);
        extractEnglishRequirements(doc, pageText, data);
        extractEntryRequirements(doc, pageText, data);
        extractScholarships(doc, pageText, data);
        extractDocumentsRequired(doc, pageText, data);

        return data;
    }

    // ── Individual field extractors ───────────────────────────────────────────

    private void extractCourseName(Document doc, CourseData data) {
        // Try the main H1 first
        Element h1 = doc.selectFirst("h1");
        if (h1 != null && !h1.text().isBlank()) {
            data.setProgramCourseName(h1.text().trim());
            return;
        }
        // Fallback: page <title>
        String title = doc.title();
        if (title != null && !title.isBlank()) {
            // Strip " | Coventry University" suffix if present
            data.setProgramCourseName(title.replaceAll("\\s*\\|.*$", "").trim());
        }
    }

    private void extractStudyLevel(Document doc, String pageText, CourseData data) {
        // Coventry pages contain "Study level: Undergraduate" or "Study level: Postgraduate"
        Pattern p = Pattern.compile("Study level[:\\s]+(Undergraduate|Postgraduate|Doctorate|PhD)",
                                    Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(pageText);
        if (m.find()) {
            data.setStudyLevel(m.group(1));
            return;
        }
        // Try breadcrumb / meta
        Element meta = doc.selectFirst("meta[name=description]");
        if (meta != null) {
            String desc = meta.attr("content");
            if (desc.toLowerCase().contains("undergraduate")) { data.setStudyLevel("Undergraduate"); return; }
            if (desc.toLowerCase().contains("postgraduate")) { data.setStudyLevel("Postgraduate"); return; }
        }
        // Infer from URL
        if (doc.location().contains("/ug/")) data.setStudyLevel("Undergraduate");
        else if (doc.location().contains("/pg/")) data.setStudyLevel("Postgraduate");
    }

    private void extractCampus(Document doc, String pageText, CourseData data) {
        // Coventry pages list campuses near the top, e.g. "CU Coventry (Coventry) and Coventry University (Coventry)"
        Pattern p = Pattern.compile(
            "(CU Coventry|CU London|CU Scarborough|Coventry University London|Coventry University\\s*\\(Coventry\\)|Coventry University Wrocław)[^.\\n]*",
            Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(pageText);
        List<String> campuses = new ArrayList<>();
        while (m.find()) {
            String c = m.group().trim();
            if (!campuses.contains(c)) campuses.add(c);
        }
        if (!campuses.isEmpty()) {
            data.setCampus(String.join("; ", campuses));
        } else {
            data.setCampus("Coventry");
        }
    }

    private void extractDuration(String pageText, CourseData data) {
        Matcher m = DURATION_PATTERN.matcher(pageText);
        List<String> durations = new ArrayList<>();
        while (m.find()) {
            String entry = m.group(1) + " year(s)";
            if (m.group(2) != null) entry += " " + m.group(2);
            if (!durations.contains(entry)) durations.add(entry);
        }
        if (!durations.isEmpty()) {
            data.setCourseDuration(String.join(" / ", durations));
        }
    }

    private void extractIntakes(String pageText, CourseData data) {
        Matcher m = INTAKE_PATTERN.matcher(pageText);
        List<String> intakes = new ArrayList<>();
        while (m.find()) {
            String intake = m.group().trim();
            if (!intakes.contains(intake)) intakes.add(intake);
        }
        if (!intakes.isEmpty()) {
            data.setAllIntakesAvailable(String.join(", ", intakes));
        }
    }

    private void extractTuitionFee(Document doc, String pageText, CourseData data) {
        // Try a fee table first (Coventry uses a <table> with fee rows)
        Elements tables = doc.select("table");
        for (Element table : tables) {
            String tableText = table.text();
            if (tableText.toLowerCase().contains("international") || tableText.toLowerCase().contains("tuition")) {
                Matcher m = TUITION_PATTERN.matcher(tableText);
                List<String> fees = new ArrayList<>();
                while (m.find()) {
                    String fee = "£" + m.group(1);
                    if (!fees.contains(fee)) fees.add(fee);
                }
                if (!fees.isEmpty()) {
                    data.setYearlyTuitionFee(String.join(" / ", fees) + " per year");
                    return;
                }
            }
        }
        // Fallback: scan full page text
        Matcher m = TUITION_PATTERN.matcher(pageText);
        if (m.find()) {
            data.setYearlyTuitionFee("£" + m.group(1) + " per year");
        }
    }

    private void extractEnglishRequirements(Document doc, String pageText, CourseData data) {
        // IELTS
        Matcher ielts = IELTS_PATTERN.matcher(pageText);
        if (ielts.find()) {
            // Grab surrounding sentence for context
            int start = Math.max(0, ielts.start() - 20);
            int end   = Math.min(pageText.length(), ielts.end() + 60);
            data.setMinIelts(pageText.substring(start, end).trim());
        }

        // PTE
        Matcher pte = PTE_PATTERN.matcher(pageText);
        if (pte.find()) {
            data.setMinPte(pte.group(1));
        }

        // TOEFL
        Matcher toefl = TOEFL_PATTERN.matcher(pageText);
        if (toefl.find()) {
            data.setMinToefl(toefl.group(1));
        }

        // Duolingo
        Matcher duo = DUOLINGO_PATTERN.matcher(pageText);
        if (duo.find()) {
            data.setMinDuolingo(duo.group(1));
        }

        // English waiver via Medium of Instruction note
        if (pageText.toLowerCase().contains("medium of instruction") ||
            pageText.toLowerCase().contains("english-taught")) {
            data.setEnglishWaiverMoi("May be available if previous study was in English (Medium of Instruction). Check the English language requirements page.");
        }

        // English waiver via Class 12 note
        if (pageText.toLowerCase().contains("class 12") ||
            pageText.toLowerCase().contains("secondary school english")) {
            data.setEnglishWaiverClass12("May be waived based on Class 12 English. Refer to English language requirements page.");
        }
    }

    private void extractEntryRequirements(Document doc, String pageText, CourseData data) {
        // GRE / GMAT — most Coventry UG courses don't require it
        if (pageText.toLowerCase().contains("gmat") || pageText.toLowerCase().contains("gre")) {
            Pattern p = Pattern.compile("(GMAT|GRE)[^.\\n]{0,80}", Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(pageText);
            if (m.find()) {
                data.setGreGmatMandatoryMinScore(m.group().trim());
            }
        } else {
            data.setGreGmatMandatoryMinScore("Not required");
        }

        // Work experience
        if (pageText.toLowerCase().contains("work experience")) {
            Pattern p = Pattern.compile("work experience[^.\\n]{0,120}", Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(pageText);
            if (m.find()) {
                data.setMandatoryWorkExp(m.group().trim());
            }
        } else {
            data.setMandatoryWorkExp("Not mandatory for this course");
        }

        // Min GPA / academic requirements
        Pattern gpaPattern = Pattern.compile(
            "(2:1|2:2|second[- ]class|first[- ]class|honours degree|Bachelor|minimum grade)[^.\\n]{0,100}",
            Pattern.CASE_INSENSITIVE);
        Matcher gpaM = gpaPattern.matcher(pageText);
        if (gpaM.find()) {
            data.setUgAcademicMinGpa(gpaM.group().trim());
        }

        // Class 12 / 12th grade requirements
        if (pageText.toLowerCase().contains("a level") || pageText.toLowerCase().contains("ucas")) {
            Pattern aLevels = Pattern.compile("(A[ -]?levels?|UCAS)[^.\\n]{0,120}", Pattern.CASE_INSENSITIVE);
            Matcher aM = aLevels.matcher(pageText);
            if (aM.find()) {
                data.setClass12BoardsAccepted(aM.group().trim());
                data.setTwelfthPassMinCgpa(aM.group().trim());
            }
        }
    }

    private void extractScholarships(Document doc, String pageText, CourseData data) {
        if (pageText.toLowerCase().contains("scholarship") || pageText.toLowerCase().contains("bursary")) {
            Pattern p = Pattern.compile(
                "(scholarship|bursary|financial support|eu bursary)[^.\\n]{0,160}",
                Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(pageText);
            List<String> items = new ArrayList<>();
            while (m.find() && items.size() < 3) {
                String s = m.group().trim();
                if (!items.contains(s)) items.add(s);
            }
            if (!items.isEmpty()) {
                data.setScholarshipAvailability(String.join(" | ", items));
                return;
            }
        }
        data.setScholarshipAvailability("Visit https://www.coventry.ac.uk/study-at-coventry/student-finance/scholarships-and-bursaries/ for available scholarships.");
    }

    private void extractDocumentsRequired(Document doc, String pageText, CourseData data) {
        // Coventry pages typically list entry requirements in an "Entry requirements" section
        Element entrySection = doc.selectFirst("[id*=entry], [class*=entry-requirements]");
        if (entrySection != null) {
            String text = entrySection.text().trim();
            if (!text.isBlank()) {
                data.setMandatoryDocumentsRequired(text.substring(0, Math.min(text.length(), 500)));
                return;
            }
        }

        // Generic keyword scan
        List<String> docs = new ArrayList<>();
        String lp = pageText.toLowerCase();
        if (lp.contains("passport")) docs.add("Passport");
        if (lp.contains("transcript")) docs.add("Academic transcripts");
        if (lp.contains("personal statement")) docs.add("Personal statement");
        if (lp.contains("reference") || lp.contains("referee")) docs.add("References/referee letters");
        if (lp.contains("english language")) docs.add("English language certificate (IELTS/TOEFL/PTE)");
        if (lp.contains("cv") || lp.contains("resume")) docs.add("CV/Resume");
        if (lp.contains("portfolio")) docs.add("Portfolio");

        if (!docs.isEmpty()) {
            data.setMandatoryDocumentsRequired(String.join(", ", docs));
        } else {
            data.setMandatoryDocumentsRequired("Academic qualifications, personal statement, references. See course page for full details.");
        }
    }
}
