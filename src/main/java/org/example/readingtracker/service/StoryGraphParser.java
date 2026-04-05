package org.example.readingtracker.service;

import lombok.extern.slf4j.Slf4j;
import org.example.readingtracker.dto.SearchResultDto;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class StoryGraphParser {

    private static final String BASE_URL   = "https://app.thestorygraph.com";
    private static final String SEARCH_URL = BASE_URL + "/browse?search_term=";
    private static final int    TIMEOUT_MS  = 10_000;
    private static final int    MAX_RETRIES = 3;
    private static final long   RETRY_DELAY = 2_000;

    private static final String[] USER_AGENTS = {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:149.0) Gecko/20100101 Firefox/149.0",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36",
    };

    private int uaIndex = 0;

    public List<SearchResultDto> search(String term) {
        Document doc = fetchWithRetry(SEARCH_URL + encode(term));
        if (doc == null) return List.of();

        Map<String, SearchResultDto> unique = new LinkedHashMap<>();
        for (Element pane : doc.select(".book-pane-content")) {
            SearchResultDto dto = parseBookPane(pane);
            if (dto != null) unique.putIfAbsent(dto.getStorygraphId(), dto);
        }
        return new ArrayList<>(unique.values());
    }

    public String fetchDescription(String storygraphId) {
        Document doc = fetchWithRetry(BASE_URL + "/books/" + storygraphId);
        if (doc == null) return null;
        Element el = doc.selectFirst(".blurb-pane .trix-content");
        return el != null ? el.text() : null;
    }


    private Document fetchWithRetry(String url) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                Connection.Response resp = Jsoup.connect(url)
                        .userAgent(nextUA())
                        .header("Accept", "text/html,application/xhtml+xml")
                        .header("Accept-Language", "en-US,en;q=0.9")
                        .header("Cache-Control", "no-cache")
                        .header("Pragma", "no-cache")
                        .header("Upgrade-Insecure-Requests", "1")
                        .timeout(TIMEOUT_MS)
                        .followRedirects(true)
                        .method(Connection.Method.GET)
                        .execute();

                return resp.parse();

            } catch (IOException e) {
                log.warn("Attempt {}/{} failed [{}]: {}", attempt, MAX_RETRIES, url, e.getMessage());
                if (attempt < MAX_RETRIES) sleep(RETRY_DELAY * attempt);
            }
        }
        log.error("All {} attempts failed: {}", MAX_RETRIES, url);
        return null;
    }

    private SearchResultDto parseBookPane(Element pane) {
        try {
            Element coverLink = pane.selectFirst(".book-cover a");
            if (coverLink == null) return null;

            String storygraphId = extractId(coverLink.attr("href"));
            if (storygraphId == null) return null;

            Element img       = pane.selectFirst(".book-cover img");
            Element titleEl   = pane.selectFirst("h3 a");
            Element authorEl  = pane.selectFirst(".font-body a");
            Element editionEl = pane.selectFirst(".toggle-edition-info-link");
            String editionText = editionEl != null ? editionEl.ownText() : "";

            List<String> genres = new ArrayList<>();
            Element desktopTags = pane.selectFirst(".book-pane-tag-section .hidden.md\\:block");
            if (desktopTags != null) {
                desktopTags.select("span.text-teal-700, span.text-teal-200").forEach(t -> {
                    String text = t.text().trim();
                    if (!text.isEmpty()) genres.add(text);
                });
            }

            return SearchResultDto.builder()
                    .storygraphId(storygraphId)
                    .title(titleEl != null ? titleEl.text() : "Unknown")
                    .author(authorEl != null ? authorEl.text() : "Unknown")
                    .coverUrl(img != null ? img.attr("src") : null)
                    .totalPages(parsePages(editionText))
                    .publicationYear(parseYear(editionText))
                    .genres(genres)
                    .build();

        } catch (Exception e) {
            log.warn("Failed to parse pane: {}", e.getMessage());
            return null;
        }
    }


    private String nextUA() { return USER_AGENTS[(uaIndex++) % USER_AGENTS.length]; }
    private String encode(String t) { return t.replace(" ", "+"); }

    private String extractId(String href) {
        if (href == null || !href.startsWith("/books/")) return null;
        String[] parts = href.split("/");
        return parts.length >= 3 ? parts[2] : null;
    }

    private Integer parsePages(String text) {
        if (text == null) return null;
        for (String part : text.split("[\\s•·]+")) {
            String clean = part.replaceAll("[^0-9]", "");
            if (clean.length() >= 1 && clean.length() <= 4) {
                try {
                    int v = Integer.parseInt(clean);
                    if (v > 0 && v < 10000) return v;
                } catch (NumberFormatException ignored) {}
            }
        }
        return null;
    }

    private Integer parseYear(String text) {
        if (text == null) return null;
        for (String part : text.split("[\\s•·]+")) {
            String clean = part.replaceAll("[^0-9]", "");
            if (clean.length() == 4) {
                try {
                    int v = Integer.parseInt(clean);
                    if (v >= 1800 && v <= 2100) return v;
                } catch (NumberFormatException ignored) {}
            }
        }
        return null;
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}