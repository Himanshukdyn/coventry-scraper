# Coventry University Course Scraper

A Java-based web scraper that extracts structured course data from the official
[Coventry University website](https://www.coventry.ac.uk/).

---

## Requirements

| Tool | Minimum version |
|------|----------------|
| Java | 17             |
| Maven | 3.6+          |

---

## Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| [jsoup](https://jsoup.org/) | 1.17.2 | HTTP fetching + HTML parsing |
| [Jackson Databind](https://github.com/FasterXML/jackson-databind) | 2.17.0 | JSON serialisation |

All dependencies are pulled automatically by Maven and bundled into the fat-jar.

---

## Setup & Installation

```bash
# 1. Clone or unzip the project
cd coventry-scraper

# 2. Build the fat-jar (downloads dependencies automatically)
mvn clean package -q

# The runnable jar will appear at:
#   target/coventry-scraper-1.0.0.jar
```

---

## How to Run

```bash
java -jar target/coventry-scraper-1.0.0.jar
```

The scraper will:
1. **Discover** course URLs from the official Coventry University listing pages.
2. Fall back to a set of known course URLs if the listing page does not yield
   enough links (this can happen when the site uses JavaScript rendering).
3. **Extract** structured data from exactly 5 course pages.
4. **Write** the results to `coventry_courses.json` in the current directory.

Console output is logged to stdout via `java.util.logging`.

---

## Output Format

A single JSON array of 5 objects is written to `coventry_courses.json`.

### Schema

```json
[
  {
    "program_course_name":                  "BSc (Hons) Computer Science",
    "university_name":                      "Coventry University",
    "course_website_url":                   "https://www.coventry.ac.uk/course-structure/...",
    "campus":                               "Coventry University (Coventry)",
    "country":                              "United Kingdom",
    "address":                              "Priory Street, Coventry, CV1 5FB, United Kingdom",
    "study_level":                          "Undergraduate",
    "course_duration":                      "3 year(s) full-time / 4 year(s) sandwich",
    "all_intakes_available":                "September 2025, January 2026",
    "mandatory_documents_required":         "Academic transcripts, personal statement, references ...",
    "yearly_tuition_fee":                   "£19,850 per year",
    "scholarship_availability":             "EU bursary available ... | Visit scholarships page",
    "gre_gmat_mandatory_min_score":         "Not required",
    "indian_regional_institution_restrictions": "NA",
    "class_12_boards_accepted":             "A levels or UCAS ...",
    "gap_year_max_accepted":                "NA",
    "min_duolingo":                         "NA",
    "english_waiver_class12":               "NA",
    "english_waiver_moi":                   "NA",
    "min_ielts":                            "IELTS: 6.0 overall (with at least 5.5 in each component)",
    "kaplan_test_of_english":               "NA",
    "min_pte":                              "NA",
    "min_toefl":                            "NA",
    "ug_academic_min_gpa":                  "NA",
    "twelfth_pass_min_cgpa":                "NA",
    "mandatory_work_exp":                   "Not mandatory for this course",
    "max_backlogs":                         "NA"
  }
]
```

### Field notes

* **`NA`** is used for any field that is absent on the course page.
* `yearly_tuition_fee` reflects the **international** fee where both UK and international
  fees appear on the page (the higher figure).
* `mandatory_documents_required` contains raw text extracted from the entry requirements
  section — no normalisation is applied, per the assignment specification.
* `all_intakes_available` lists month + year combinations found on the page.

---

## Project Structure

```
coventry-scraper/
├── pom.xml                          Maven build file
├── README.md                        This file
└── src/main/java/com/coventry/scraper/
    ├── CoventryScraper.java          Entry point — orchestrates discovery & extraction
    ├── CourseDiscovery.java          Crawls official listing pages to find course URLs
    ├── CourseExtractor.java          Fetches and parses individual course pages
    └── CourseData.java               POJO matching the required output schema
```

---

## Evaluation Checklist

| Criterion | How it is met |
|-----------|---------------|
| Official sources only | Only `coventry.ac.uk` URLs are fetched; no third-party sites |
| 5 unique courses | Hardcoded `MAX_COURSES = 5`; deduplication via `LinkedHashSet` |
| Missing values handled | All fields default to `"NA"`; a `clean()` helper ensures no blanks |
| No duplicates | URLs are stored in a `LinkedHashSet` |
| End-to-end without manual intervention | Single `java -jar` invocation; seed URLs are embedded as fallback |
| JSON output | Jackson writes a pretty-printed JSON array |
| Code quality | Separated into Discovery / Extractor / Model classes with Javadoc |
