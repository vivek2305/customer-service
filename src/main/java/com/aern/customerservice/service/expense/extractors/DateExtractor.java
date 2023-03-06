package com.aern.customerservice.service.expense.extractors;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

public class DateExtractor {
    public static LocalDate localDate(Long value) {
       Date date = new Date(value);
        SimpleDateFormat df2 = new SimpleDateFormat("YYYY-MM-dd");
        LocalDate localDate = LocalDate.parse(df2.format(date));
        return localDate;
    }
}
