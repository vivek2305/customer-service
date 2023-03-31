package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MerchantExtractor {
    public static final String GENERIC_MERCHANT_PATTERN =
            "(?<=at\\s|on\\s|on\\s\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}\\s)(?:[A-Za-z0-9-]+\\s?)+";
    public static final String GENERIC_UPI_MERCHANT_PATTERN = "(?<=to\\sVPA\\s)([^\\s(]+)@\\S+";

    public static final String NEW_MERCHANT_PATTERN = "\\b(zomato|zomato-order|swiggy|swiggyupi|dominospizzaonline" +
            "|dominospizza|swiggystores|swiggyinstamart|dunzodigital|dunzo|zepto|bigbasket|grofers|grofersindia" +
            "|uber|uberrides|lazypay" +
            "|ola|olamoney1|ola money|rapido|makemytrip|amazonupi|amazon|ikea|amazon pay|paytm|card|freecharge" +
            "|cred|cred.club|amex|bhim|Airtel|vi|jio|bsnl|hathway|act|broadband|recharge|mobikwik|phonePe" +
            "|ibibo|tata sky|easemytrip|airbnb|oyo|flipkart|myntra|ajio|snapdeal|netmeds|1mg|pharmeasy|licious" +
            "|freshtohome|fth|country delight|blinkit|upi|netbanking)\\b";
    public static final String CARD_PATTERN = "\\b(Axis.*CARD|HDFC.*CARD|Kotak.*CARD|Yes.*CARD|ICICI.*CARD|Amex.*CARD" +
            "|SBI.*CARD|Union.*CARD|Standard Chartered.*CARD|Citibank.*CARD|HSBC.*CARD|DBS.*CARD|RBL.*CARD|IDBI.*CARD" +
            "|Canara.*CARD|PNB.*CARD|Bank of India.*CARD|Bank of Baroda.*CARD|IndusInd.*CARD|Federal Bank.*CARD" +
            "|Slice.*CARD|One.*CARD|Jupiter.*CARD|citi)\\b";
    public static final String CASH_PATTERN = "\\b(deposit|withdrawn|withdrawal|w/d|deposited)\\b";

    public static String findMerchant(String message) {
        String merchant = "UNKNOWN";
        Matcher upiMatcher = Pattern.compile(NEW_MERCHANT_PATTERN, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher cardMatcher = Pattern.compile(CARD_PATTERN, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher genericCardMatcher = Pattern.compile(GENERIC_MERCHANT_PATTERN, Pattern.CASE_INSENSITIVE)
                .matcher(message);
        Matcher genericUpiMatcher = Pattern.compile(GENERIC_UPI_MERCHANT_PATTERN, Pattern.CASE_INSENSITIVE)
                .matcher(message);
        Matcher cashMatcher = Pattern.compile(CASH_PATTERN, Pattern.CASE_INSENSITIVE).matcher(message);
        if (upiMatcher.find()) {
            merchant = upiMatcher.group();
        } else if (cardMatcher.find()) {
            merchant = cardMatcher.group();
        } else if (genericUpiMatcher.find()) {
            merchant = genericCardMatcher.group(1);
            merchant = merchant.replaceAll("-@.*|\\..*", "");
            merchant = merchant.replace("VPA", "").trim();
        } else if (genericCardMatcher.find()){
            merchant = genericCardMatcher.group().trim().split("\\s")[0];
        } else if (cashMatcher.find()) {
            merchant = "CASH";
        }
        return merchant.toLowerCase();
    }
}