package com.aern.customerservice.model.graph;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class GraphMessageData {

    private LocalDate date;
    private String month;
    private Double amount;
    private String year;
    private String time;
    private String category;
    private String icon;
    private Double maxAmount;
    private Double minAmount;
    private Double avgAmount;
}
