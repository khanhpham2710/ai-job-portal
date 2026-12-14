package com.khanh.job.security;

public final class JwtClaims {
    public static final String USER_ID = "userId";
    public static final String EMAIL = "email";
    public static final String ROLES = "roles";

    public static final String PERMISSIONS = "permissions";
    public static final String TYPE = "type";
    public static final String TYPE_REFRESH = "refresh";
    public static final String SESSION_ID = "sessionId";

    private JwtClaims() {}
}
