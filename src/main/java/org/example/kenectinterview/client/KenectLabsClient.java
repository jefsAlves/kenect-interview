package org.example.kenectinterview.client;

import java.util.ArrayList;
import java.util.List;
import org.example.kenectinterview.exception.ExternalApiException;
import org.example.kenectinterview.model.Contact;
import org.example.kenectinterview.model.PageResult;
import org.example.kenectinterview.response.KenectContactResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class KenectLabsClient {

    private static final Logger log = LoggerFactory.getLogger(KenectLabsClient.class);
    private static final String SOURCE = "KENECT_LABS";

    private final WebClient webClient;

    public KenectLabsClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public List<Contact> fetchAllContacts() {
        List<Contact> results = new ArrayList<>();

        try {
            // First page: no page parameter as per requirements
            PageResult<KenectContactResponse> currentPage = fetchPage(null);
            int totalPages = currentPage.totalPages();
            log.info("Total pages to fetch: {}", totalPages);

            while (true) {
                List<Contact> pageContacts = map(currentPage.contacts());
                log.info(
                        "Processing page {}/{}: received {} contacts (IDs: {} to {})",
                        currentPage.currentPage(),
                        totalPages,
                        pageContacts.size(),
                        pageContacts.isEmpty() ? "N/A" : pageContacts.get(0).id(),
                        pageContacts.isEmpty()
                                ? "N/A"
                                : pageContacts.get(pageContacts.size() - 1).id());
                results.addAll(pageContacts);
                log.info("Total contacts accumulated so far: {}", results.size());

                if (!currentPage.hasNext()) {
                    log.info(
                            "Successfully fetched all {} contacts from {} pages",
                            results.size(),
                            totalPages);
                    return results;
                }

                // Subsequent pages: use page parameter
                currentPage = fetchPage(currentPage.nextPage());
            }
        } catch (WebClientResponseException e) {
            log.error(
                    "HTTP error while fetching contacts: {} - {}",
                    e.getStatusCode(),
                    e.getMessage());
            throw new ExternalApiException(
                    "Failed to fetch contacts from Kenect Labs API: HTTP " + e.getStatusCode(), e);
        } catch (WebClientRequestException e) {
            log.error("Network error while fetching contacts: {}", e.getMessage());
            throw new ExternalApiException(
                    "Network error while fetching contacts from Kenect Labs API", e);
        } catch (Exception e) {
            log.error("Unexpected error while fetching contacts: {}", e.getMessage(), e);
            throw new ExternalApiException("Unexpected error while fetching contacts", e);
        }
    }

    private PageResult<KenectContactResponse> fetchPage(Integer pageNumber) {
        String pageDesc = pageNumber == null ? "first page (no param)" : "page " + pageNumber;

        try {
            PageResult<KenectContactResponse> pageResult =
                    webClient
                            .get()
                            .uri(
                                    uri -> {
                                        var builder = uri.path("/api/v1/contacts");
                                        // Only add page parameter for pages other than the first
                                        if (pageNumber != null) {
                                            builder.queryParam("page", pageNumber);
                                        }
                                        return builder.build();
                                    })
                            .retrieve()
                            .toEntityList(KenectContactResponse.class)
                            .map(PageResult::from)
                            // using "block" here is purely for simplicity, but in real-world,
                            // high-traffic apps, we'd adopt a non-blocking flow
                            .block();

            if (pageResult == null) {
                log.error("Received null response from Kenect Labs API for {}", pageDesc);
                throw new ExternalApiException(
                        "Received null response from Kenect Labs API for " + pageDesc);
            }

            return pageResult;
        } catch (WebClientResponseException | WebClientRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error fetching {}: {}", pageDesc, e.getMessage());
            throw new ExternalApiException("Failed to fetch " + pageDesc, e);
        }
    }

    private List<Contact> map(List<KenectContactResponse> contacts) {
        return contacts.stream()
                .map(
                        c ->
                                new Contact(
                                        c.id(),
                                        c.name(),
                                        c.email(),
                                        SOURCE,
                                        c.createdAt(),
                                        c.updatedAt()))
                .toList();
    }
}
