package com.gatezy.common.constants;

public final class ValidationConstants {

    public static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    public static final String PASSWORD_MESSAGE =
            "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character (@$!%*?&)";

    public static final String COLLEGE_ID_PATTERN = "^[A-Za-z0-9\\-]{3,50}$";
    public static final String COLLEGE_ID_MESSAGE =
            "College ID must be 3-50 characters, alphanumeric and dashes only";

    public static final String PHONE_PATTERN = "^[0-9]{10,15}$";
    public static final String PHONE_MESSAGE = "Phone number must be 10-15 digits";

    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 100;
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 128;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    private ValidationConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
