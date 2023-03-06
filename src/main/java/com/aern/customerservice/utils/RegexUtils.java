package com.aern.customerservice.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class RegexUtils {

    public static final String PHONE_REGEX = "^\\d{10}$";
    public static final String OTP_REGEX = "^\\d{4}$";

}
