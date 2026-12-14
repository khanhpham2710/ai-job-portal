package com.khanh.job.user_service.dto.dao;

import java.util.List;
import org.springframework.security.core.GrantedAuthority;

public record AuthoritiesDTO(List<String> roles, List<String> permissions, List<GrantedAuthority> allAuthorities) {}
