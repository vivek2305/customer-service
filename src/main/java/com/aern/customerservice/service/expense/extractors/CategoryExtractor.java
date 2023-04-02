package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CategoryExtractor {

    private static final String FOOD_REGEX = "\\b(swiggy|swiggyupi|zomato|zomato-order|dominospizzaonline" +
            "|dominos|dominospizza)\\b";
    private static final String GROCERY_REGEX = "\\b(swiggystores|swiggyinstamart|dunzodigital|dunzo|zepto" +
            "|grofers|grofersindia|blinkit|bigbasket)\\b";

    private static final String TRAVEL_REGEX = "\\b(uber|uberrides|ola|rapido|olamoney1|ola money|makemytrip)\\b";

    private static final String SHOPPING_REGEX ="\\b(amazonpay|amazonupi|amazon|ikea|flipkart|myntra|ajio|reliance)\\b";

    private static final String WALLET_REGEX = "\\b(freecharge|bhim|phonepe|mobikwik|paytm|whatsapp pay|airtel money)\\b";

    public static final String CARD_PATTERN = "\\b(Axis.*CARD|HDFC.*CARD|Kotak.*CARD|Yes.*CARD|ICICI.*CARD|Amex.*CARD" +
            "|SBI.*CARD|Union.*CARD|Standard Chartered.*CARD|Citibank.*CARD|HSBC.*CARD|DBS.*CARD|RBL.*CARD|IDBI.*CARD" +
            "|Canara.*CARD|PNB.*CARD|Bank of India.*CARD|Bank of Baroda.*CARD|IndusInd.*CARD|Federal Bank.*CARD" +
            "|Slice.*CARD|One.*CARD|Jupiter.*CARD|citi)\\b";

    public static final String CASH_PATTERN = "\\b(deposit|withdrawn|withdrawal|w/d|deposited)\\b";
    public static final String TRANSFER_PATTERN = "\\b(netbanking|upi|cr|credited|deposit|received|refund|reversal" +
            "|dr|debited|payment|spent|sent|paid)\\b";

    public static String findCategory(String message) {

       Matcher foodMatcher = Pattern.compile(FOOD_REGEX, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher groceryMatcher = Pattern.compile(GROCERY_REGEX, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher travelMatcher = Pattern.compile(TRAVEL_REGEX, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher shoppingMatcher = Pattern.compile(SHOPPING_REGEX, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher walletMatcher = Pattern.compile(WALLET_REGEX, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher cardMatcher = Pattern.compile(CARD_PATTERN, Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher cashMatcher = Pattern.compile(CASH_PATTERN,Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher transferMatcher = Pattern.compile(TRANSFER_PATTERN,Pattern.CASE_INSENSITIVE).matcher(message);
        if (foodMatcher.find()) {
            return "FOOD";
        } else if (groceryMatcher.find()) {
            return "GROCERY";
        } else if (travelMatcher.find()) {
            return "TRAVEL";
        } else if (shoppingMatcher.find()) {
            return "SHOPPING";
        } else if (walletMatcher.find()) {
            return "WALLET";
        } else if (cardMatcher.find()) {
            return "CARD";
        } else if (cashMatcher.find()) {
            return "CASH";
        } else if (transferMatcher.find()) {
            return "TRANSFERS";
        }
        return "UNKNOWN";
    }
}
