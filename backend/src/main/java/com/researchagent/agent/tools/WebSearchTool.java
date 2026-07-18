package com.researchagent.agent.tools;

import com.researchagent.service.VectorIngestionService;
import com.researchagent.service.WebScraperService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSearchTool {

    private final WebScraperService webScraperService;
    private final VectorIngestionService vectorIngestionService;

    @Tool("Search the web for a given query to find relevant URLs. Always use this first to find sources.")
    public List<String> searchWeb(String query) {
        log.info("Agent called searchWeb tool with query: {}", query);
        List<String> urls = new ArrayList<>();
        try {
            // Using DuckDuckGo Lite for simple, API-key-free HTML search scraping
            String searchUrl = "https://lite.duckduckgo.com/lite/";
            Document doc = Jsoup.connect(searchUrl)
                    .data("q", query)
                    .post();

            Elements links = doc.select("a.result-url");
            for (Element link : links) {
                String href = link.attr("href");
                if (href != null && href.startsWith("http")) {
                    urls.add(href);
                }
                if (urls.size() >= 5) break; // Limit to top 5 results to save time
            }
        } catch (Exception e) {
            log.error("Web search failed for query: {}", query, e);
        }
        return urls;
    }

    @Tool("Scrape a specific URL to extract its text content and save it to the knowledge base.")
    public String scrapeAndStoreUrl(String url) {
        log.info("Agent called scrapeAndStoreUrl tool for URL: {}", url);
        String text = webScraperService.scrapeTextFromUrl(url);
        
        if (text != null && !text.isEmpty()) {
            // Ingest into ChromaDB for the Summarizer/Fact-Checker to use later if needed
            vectorIngestionService.ingestScrapedData(url, text);
            
            // Return a truncated version to the agent to avoid blowing up the context window
            int limit = Math.min(text.length(), 2000);
            return "Successfully scraped and stored. Preview: " + text.substring(0, limit) + "...";
        }
        return "Failed to extract content from the URL.";
    }
}