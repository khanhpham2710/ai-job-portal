package com.khanh.job.user_service.service.impl;

import com.khanh.job.user_service.dto.response.CalendarResponse.*;
import com.khanh.job.user_service.service.GoogleCalendarService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class GoogleCalendarServiceImpl implements GoogleCalendarService {
    private final RestClient restClient;

    private GoogleCalendarServiceImpl(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Override
    public List<CalendarEventResponse> getEvents(OAuth2AccessToken token) {

        log.info("================================");
        log.info("GOOGLE CALENDAR API CALL STARTED");
        log.info("Token type: " + token.getTokenType());
        log.info("Token expires at: " + token.getExpiresAt());
        log.info("================================");

        GoogleCalendarApiResponse response = restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("www.googleapis.com")
                        .path("/calendar/v3/calendars/primary/events")
                        .queryParam("timeMin", Instant.now().toString())
                        .queryParam(
                                "timeMax",
                                Instant.now().plus(60, ChronoUnit.DAYS).toString())
                        .queryParam("maxResults", 10)
                        .queryParam("orderBy", "startTime")
                        .queryParam("singleEvents", true)
                        .build())
                .headers(headers -> headers.setBearerAuth(token.getTokenValue()))
                .retrieve()
                .body(GoogleCalendarApiResponse.class);

        log.info("Google Calendar API response received");

        if (response == null || response.items() == null) {
            log.info("No calendar events found");
            return List.of();
        }

        log.info("Total events received: {}", response.items().size());

        return response.items().stream()
                .map(event -> new CalendarEventResponse(
                        event.id(),
                        event.summary(),
                        event.description(),
                        event.status(),
                        event.htmlLink(),
                        getDateTime(event.start()),
                        getDateTime(event.end())))
                .toList();
    }

    private @Nullable String getDateTime(GoogleCalendarApiResponse.@Nullable EventDateTime dateTime) {

        if (dateTime == null) {
            return null;
        }

        return dateTime.dateTime() != null ? dateTime.dateTime() : dateTime.date();
    }
}
