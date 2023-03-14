package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AmountExtractor {

    public static final String AMOUNT_REGEX = "\\b(?:INR|Rs?\\.?)\\s*([0-9,]+(?:\\.[0-9]+)?)\\b";
    public static final String AMOUNT_RUPEE_SYMBOL = "₹(\\d+(?:\\.\\d{1,2})?)";

    public static Double amount(String message) {
        Matcher amountRegex = Pattern.compile(AMOUNT_REGEX , Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher amountRegex1 = Pattern.compile(AMOUNT_RUPEE_SYMBOL , Pattern.CASE_INSENSITIVE).matcher(message);
        if (amountRegex.find()) {
            String match = amountRegex.group(1);
            try {
                return Double.parseDouble(match.replaceAll(",", ""));
            } catch (NumberFormatException e) {
                // Ignore non-numeric matches
            }
        } else if (amountRegex1.find()){
            String amount = amountRegex1.group(1);
            try {
                return Double.parseDouble(amount.replaceAll(",", ""));
            } catch (NumberFormatException e) {
                // Ignore non-numeric matches
            }
        }
        return 0.0;
    }
}
