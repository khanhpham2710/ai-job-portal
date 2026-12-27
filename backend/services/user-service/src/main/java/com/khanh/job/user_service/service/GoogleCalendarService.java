package com.khanh.job.user_service.service;

import com.khanh.job.user_service.dto.response.CalendarResponse;
import java.util.List;
import org.springframework.security.oauth2.core.OAuth2AccessToken;

public interface GoogleCalendarService {
    List<CalendarResponse.CalendarEventResponse> getEvents(OAuth2AccessToken token);
}
