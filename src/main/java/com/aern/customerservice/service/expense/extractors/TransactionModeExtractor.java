package com.aern.customerservice.service.expense.extractors;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransactionModeExtractor {

    private static final String transactionModeRegex = "\\b(cr|dr|credited|debited|transfer|payment|deposit|withdrawal" +
            "|sent|spent)\\b";

    public static String transactionMode(String message) {
        String transactionMode = "null";
        Pattern pattern = Pattern.compile(transactionModeRegex, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            transactionMode = matcher.group(1);
        }
        transactionMode = transactionMode.toLowerCase();
        return transactionModes(transactionMode);
    }

    public static String transactionModes(String transactionMode) {
        if (transactionMode.equals("credited") || transactionMode.equals("deposit")
                || transactionMode.equals("cr") || transactionMode.equals("received")) {
            return "CREDIT";
        } else if (transactionMode.equals("dr") || transactionMode.equals("debited")
                || transactionMode.equals("payment") || transactionMode.equals("withdrawl")
                || transactionMode.equals("spent") || transactionMode.equals("sent")) {
            return "DEBIT";
        }
        else {
            return "OTHERS";
        }
    }
}
