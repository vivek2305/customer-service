package com.aern.customerservice.model.expenses;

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
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MessageTransaction {

    private String expenseRefNo;
    private Double amount;
    private String paymentMode;
    private String transactionType;
    private String merchant;
    private String category;
    private String transactionTime;
    private LocalDate transactionDate;
    private String sms;
    private String iconLink;
}
