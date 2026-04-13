package com.coventry.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Discovers course page URLs directly from the Coventry University website.
 * Crawls the undergraduate and postgraduate A-Z listings.
 */
public class CourseDiscovery {

    private static final Logger LOGGER = Logger.getLogger(CourseDiscovery.class.getName());

    // Official Coventry University course listing pages
    private static final String[] SEED_URLS = {
        "https://www.coventry.ac.uk/study-at-coventry/undergraduate-study/",
        "https://www.coventry.ac.uk/study-at-coventry/postgraduate-study/"
    };

    // Pattern that matches individual course pages under /course-structure/
    private static final Pattern COURSE_URL_PATTERN =
        Pattern.compile("https://www\\.coventry\\.ac\\.uk/course-structure/[^\"'\\s]+");

    // Hard-coded seed course URLs from official site (discovered via search, used as fallback
    // if the listing page does not yield enough links due to JS rendering)
    private static final String[] KNOWN_COURSE_URLS = {
        "https://www.coventry.ac.uk/course-structure/ug/eec/computer-science-mscibsc-hons/",
        "https://www.coventry.ac.uk/course-structure/ug/eec/software-engineering-bsc/",
        "https://www.coventry.ac.uk/course-structure/ug/fbl/international-business-management-bsc-hons/",
        "https://www.coventry.ac.uk/course-structure/ug/hls/forensic-science-bsc-hons/",
        "https://www.coventry.ac.uk/course-structure/ug/eec/interactive-media-and-web-technologies-bsc-hons/"
    };

    private static final int CONNECT_TIMEOUT_MS = 15_000;

    /**
     * Attempts to discover course URLs by crawling official listing pages.
     * Falls back to the known URL list if live crawling does not yield enough results.
     *
     * @param maxCourses maximum number of URLs to return
     * @return deduplicated list of course page URLs
     */
    public List<String> discoverCourseUrls(int maxCourses) {
        Set<String> discovered = new LinkedHashSet<>();

        // Try crawling the listing pages first
        for (String seed : SEED_URLS) {
            if (discovered.size() >= maxCourses) break;
            try {
                LOGGER.info("Crawling seed page: " + seed);
                Document doc = Jsoup.connect(seed)
                    .userAgent("Mozilla/5.0 (compatible; CoventryCourseScraper/1.0)")
                    .timeout(CONNECT_TIMEOUT_MS)
                    .get();

                extractCourseLinks(doc, discovered, maxCourses);
            } catch (IOException e) {
                LOGGER.warning("Could not crawl " + seed + ": " + e.getMessage());
            }
        }

        // Supplement / fall back with known URLs
        if (discovered.size() < maxCourses) {
            LOGGER.info("Supplementing with known course URLs (discovered so far: " + discovered.size() + ")");
            for (String url : KNOWN_COURSE_URLS) {
                if (discovered.size() >= maxCourses) break;
                discovered.add(url);
            }
        }

        return new ArrayList<>(discovered).subList(0, Math.min(maxCourses, discovered.size()));
    }

    /**
     * Extracts links to individual course pages from a listing document.
     */
    private void extractCourseLinks(Document doc, Set<String> collected, int max) {
        Elements links = doc.select("a[href]");
        for (Element link : links) {
            if (collected.size() >= max) break;
            String href = link.absUrl("href");
            // Keep only official course-structure pages
            if (href.contains("coventry.ac.uk/course-structure/")) {
                // Strip query strings and anchors for a clean canonical URL
                String canonical = href.split("[?#]")[0];
                if (!canonical.endsWith("/")) canonical += "/";
                collected.add(canonical);
            }
        }
    }
}
