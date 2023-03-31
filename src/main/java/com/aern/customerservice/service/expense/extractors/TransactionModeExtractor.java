package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransactionModeExtractor {
    private static final String debitModeRegex = "\\b(dr|debited|payment|withdrawal|spent|sent|withdrawn|paid|w/d" +
            "|debit|debited for|not you|dispute|block|paying|card transaction)\\b";
    private static final String creditModeRegex = "\\b(cr|credited|credited to|deposit|received|refund|reversal)";

    public static String transactionMode(String message) {
        Matcher debitPattern = Pattern.compile(debitModeRegex,Pattern.CASE_INSENSITIVE).matcher(message);
        Matcher creditPattern = Pattern.compile(creditModeRegex,Pattern.CASE_INSENSITIVE).matcher(message);
        if (debitPattern.find()) {
            return "DEBIT";
        } else if (creditPattern.find()) {
            return "CREDIT";
        }
        return "OTHERS";
    }
}
