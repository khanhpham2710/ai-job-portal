package com.khanh.job.user_service.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class CalendarResponse {
    public static record CalendarEventResponse(
            String id,
            String summary,
            String description,
            String status,
            String htmlLink,
            @Nullable String start,
            @Nullable String end) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GoogleCalendarApiResponse(@Nullable List<GoogleCalendarApiEvent> items) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record GoogleCalendarApiEvent(
                String id,
                String summary,
                String description,
                String status,
                String htmlLink,
                EventDateTime start,
                EventDateTime end) {}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record EventDateTime(String dateTime, String date) {}
    }
}
