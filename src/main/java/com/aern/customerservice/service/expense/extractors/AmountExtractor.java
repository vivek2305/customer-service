package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AmountExtractor {

    public static final String AMOUNT_REGEX_NORMAL = "\\b(?:INR|Rs?\\.?)\\s*([0-9,]+(?:\\.[0-9]+)?)\\b";

    public static Double amount(String message) {
        Matcher amountRegex = Pattern.compile(AMOUNT_REGEX_NORMAL , Pattern.CASE_INSENSITIVE).matcher(message);
        while (amountRegex.find()) {
            String match = amountRegex.group(1);
            try {
                return Double.parseDouble(match.replaceAll(",", ""));
            } catch (NumberFormatException e) {
                // Ignore non-numeric matches
            }
        }
        return 0.0;
    }
}
