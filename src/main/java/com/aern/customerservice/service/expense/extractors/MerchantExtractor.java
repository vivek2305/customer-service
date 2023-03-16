package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MerchantExtractor {
    public static final String cardPattern = "\\b(Axis.*CARD|HDFC.*CARD|Kotak.*CARD|Yes.*CARD|ICICI.*CARD|Amex.*CARD" +
            "|SBI.*CARD|Union.*CARD|Standard Chartered.*CARD|Citibank.*CARD|HSBC.*CARD|DBS.*CARD|RBL.*CARD|IDBI.*CARD" +
            "|Canara.*CARD|PNB.*CARD|Bank of India.*CARD|Bank of Baroda.*CARD|IndusInd.*CARD|Federal Bank.*CARD)\\b";

    public static final String MERCHANT_PATTERN =
            "(?<=at\\s|on\\s|on\\s\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}\\s)(?:[A-Za-z0-9-]+\\s?)+";
    public static final String UPI_MERCHANT_PATTERN = "(?<=to\\sVPA\\s)([^\\s(]+)@\\S+";


    public static final String getMerchant(String message) {

        Matcher merchantMatcher = Pattern.compile(MERCHANT_PATTERN,Pattern.CASE_INSENSITIVE).matcher(message.toLowerCase());
        Matcher upiMerchantMatcher = Pattern.compile(UPI_MERCHANT_PATTERN,Pattern.CASE_INSENSITIVE).matcher(message.toLowerCase());

        if (upiMerchantMatcher.find()) {
            String merchant = upiMerchantMatcher.group(1);
            merchant = merchant.replaceAll("-@.*|\\..*", "");
            merchant = merchant.replace("VPA", "").trim();
            return merchant.toLowerCase();
        } else if (merchantMatcher.find()) {
            String merchant = merchantMatcher.group().trim().split("\\s")[0];
            return merchant.toLowerCase();
        }
        return null;
    }
}
