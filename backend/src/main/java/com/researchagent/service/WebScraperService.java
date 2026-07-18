package com.researchagent.service;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WebScraperService {

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final int TIMEOUT_MILLIS = 10000;

    public String scrapeTextFromUrl(String url) {
        log.info("Scraping URL: {}", url);
        try {
            Document document = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MILLIS)
                    .get();

            // Extract visible text from the body, stripping out HTML tags, scripts, and styles
            String text = document.body().text();
            
            if (text == null || text.trim().isEmpty()) {
                log.warn("No text found at URL: {}", url);
                return "";
            }
            
            return text;
        } catch (Exception e) {
            log.error("Failed to scrape URL: {}. Error: {}", url, e.getMessage());
            return ""; // Return empty string to prevent workflow failure on a single bad link
        }
    }
}