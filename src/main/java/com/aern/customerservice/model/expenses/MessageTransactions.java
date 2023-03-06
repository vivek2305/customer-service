package com.aern.customerservice.model.expenses;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MessageTransactions {

    private List<MessageTransaction> transactionList;
    private MessageTransaction transaction;
    private Double creditAmount;
    private Double debitAmount;
    private Long totalElements;
}
