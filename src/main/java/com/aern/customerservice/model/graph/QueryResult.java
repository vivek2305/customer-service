package com.aern.customerservice.model.graph;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryResult {

    private LocalDate date;
    private String month;
    private String year;
    private Double totalAmount;
}
