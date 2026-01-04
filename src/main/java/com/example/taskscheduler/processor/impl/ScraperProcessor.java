package com.example.taskscheduler.processor.impl;

import com.example.taskscheduler.model.Job;
import com.example.taskscheduler.processor.JobProcessor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

@Slf4j
@Component("SCRAPE")
public class ScraperProcessor implements JobProcessor {

    @Override
    public void process(Job job) throws Exception {
        String url = job.getPayload();
        log.info("Scraping URL: {}", url);

        if (!url.startsWith("http")) {
            throw new IllegalArgumentException("Invalid URL: " + url);
        }

        Document doc = Jsoup.connect(url)
                .userAgent(
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                .timeout(5000)
                .get();

        String title = doc.title();
        log.info("Scraped Title: {}", title);

        job.setResult("Title: " + title);
    }
}
