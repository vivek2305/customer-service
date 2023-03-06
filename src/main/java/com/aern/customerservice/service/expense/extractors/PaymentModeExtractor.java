package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PaymentModeExtractor {
    public static final String paymodeRegex = "\\b(IMPS|NEFT|UPI|RTGS|CARD|LazyPay|Paytm|Amazon Pay|Freecharge|Mobikwik" +
            "|Ola Money|Airtel Money|JioMoney|Samsung Pay|BHIM|Truecaller Pay|WhatsApp Pay)\\b";
    public static String payMode(String message) {
        String paymentMode = "OTHERS";
        Pattern pattern = Pattern.compile(paymodeRegex , Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            paymentMode = matcher.group();
        }
        return paymentMode.toLowerCase();
    }
}
