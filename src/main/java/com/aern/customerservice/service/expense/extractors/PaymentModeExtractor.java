package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PaymentModeExtractor {
    public static final String paymodeRegex = "\\b(IMPS|NEFT|UPI|RTGS|CARD|LazyPay|Paytm|Amazon Pay|Freecharge|Mobikwik" +
            "|Ola Money|Airtel Money|JioMoney|Samsung Pay|BHIM|Truecaller Pay|WhatsApp Pay|Phonepe|inb" +
            "|internet netbanking|netbanking|internet banking|alert|bank transaction|atm|deposit|cash)\\b";
    public static String payMode(String message) {
        String paymentMode = "";
        Matcher matcher = Pattern.compile(paymodeRegex , Pattern.CASE_INSENSITIVE).matcher(message);
        if (matcher.find()) {
            paymentMode = matcher.group();
        }else {
            paymentMode = "OTHERS";
        }
        return paymentMode.toLowerCase();
    }
}
