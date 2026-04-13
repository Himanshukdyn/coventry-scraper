package com.coventry.scraper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Main entry point for the Coventry University course scraper.
 * Discovers course URLs from the official website and extracts structured data.
 */
public class CoventryScraper {

    private static final Logger LOGGER = Logger.getLogger(CoventryScraper.class.getName());
    private static final int MAX_COURSES = 5;
    private static final String OUTPUT_FILE = "coventry_courses.json";

    public static void main(String[] args) {
        LOGGER.info("Starting Coventry University Course Scraper...");

        CourseDiscovery discovery = new CourseDiscovery();
        CourseExtractor extractor = new CourseExtractor();

        // Step 1: Discover course URLs
        LOGGER.info("Discovering course URLs...");
        List<String> courseUrls = discovery.discoverCourseUrls(MAX_COURSES);

        if (courseUrls.isEmpty()) {
            LOGGER.severe("No course URLs discovered. Exiting.");
            return;
        }

        LOGGER.info("Discovered " + courseUrls.size() + " course URLs.");

        // Step 2: Extract structured data for each course
        List<CourseData> courses = new ArrayList<>();
        for (String url : courseUrls) {
            LOGGER.info("Extracting data from: " + url);
            try {
                CourseData course = extractor.extractCourseData(url);
                if (course != null) {
                    courses.add(course);
                    LOGGER.info("  -> Extracted: " + course.getProgramCourseName());
                }
            } catch (Exception e) {
                LOGGER.warning("Failed to extract data from " + url + ": " + e.getMessage());
            }
        }

        // Step 3: Write to JSON
        LOGGER.info("Writing " + courses.size() + " courses to " + OUTPUT_FILE);
        writeJson(courses);

        LOGGER.info("Done! Output written to " + OUTPUT_FILE);
    }

    private static void writeJson(List<CourseData> courses) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            mapper.writeValue(new File(OUTPUT_FILE), courses);
        } catch (Exception e) {
            LOGGER.severe("Failed to write JSON: " + e.getMessage());
        }
    }
}
