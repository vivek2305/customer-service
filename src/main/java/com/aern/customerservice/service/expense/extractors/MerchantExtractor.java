package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MerchantExtractor {
    public static final String cardPattern = "\\b(Axis.*CARD|HDFC.*CARD|Kotak.*CARD|Yes.*CARD|ICICI.*CARD|Amex.*CARD" +
            "|SBI.*CARD|Union.*CARD|Standard Chartered.*CARD|Citibank.*CARD|HSBC.*CARD|DBS.*CARD|RBL.*CARD|IDBI.*CARD" +
            "|Canara.*CARD|PNB.*CARD|Bank of India.*CARD|Bank of Baroda.*CARD|IndusInd.*CARD|Federal Bank.*CARD)\\b";

    public static final String MERCHANT_PATTERN =
            "(?<=at\\s|on\\s|on\\s\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}\\s)(?:[A-Za-z0-9-]+\\s?)+";
    public static final String UPI_MERCHANT_PATTERN = "(?:(?<=to\\s)[^@]+)|(?:(?<=to\\s)[^\\s]+@[^\\s]+)\n";

    public static final String getMerchant(String message) {

        Matcher merchantMatcher = Pattern.compile(MERCHANT_PATTERN).matcher(message.toLowerCase());
        Matcher upiMerchantMatcher = Pattern.compile(UPI_MERCHANT_PATTERN).matcher(message.toLowerCase());

        if (upiMerchantMatcher.find()) {
            String merchant = upiMerchantMatcher.group();
            merchant = merchant.replaceAll("-@.*|\\..*", "");
            merchant = merchant.replace("VPA", "").trim();
            return merchant.toLowerCase();
        } else if (merchantMatcher.find()) {
            String merchant = merchantMatcher.group().trim().split("\\s")[0];
            return merchant.toLowerCase();
        }
        return null;
    }

    public static String getMerchants(String message) {

        Pattern upiRegex = Pattern.compile(UPI_MERCHANT_PATTERN);
        Matcher upiMatcher = upiRegex.matcher(message);
        if (upiMatcher.find()) {
            String merchant = upiMatcher.group();
            merchant = merchant.replaceAll("-@.*|\\..*", "");
            merchant = merchant.replace("VPA", "").trim();
            return merchant.toLowerCase();
        }

        Pattern cardRegex = Pattern.compile(cardPattern, Pattern.CASE_INSENSITIVE);
        Matcher cardMatcher = cardRegex.matcher(message);
        if (cardMatcher.find()) {
            String merchant = cardMatcher.group(1);
            merchant = merchant.replaceAll("\\d{4}\\s*", "");
            return merchant.toLowerCase();
        }

        return "other";
    }

}
