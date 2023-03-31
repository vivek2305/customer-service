package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.ExpenseApi;
import com.aern.customerservice.model.expenses.ExpenseRequest;
import com.aern.customerservice.model.expenses.MessageTransactions;
import com.aern.customerservice.model.expenses.SingleExpenseRequest;
import com.aern.customerservice.service.expense.ExpenseApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExpenseApiResource implements ExpenseApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExpenseApiResource.class);

    private final ExpenseApiService expenseApiService;

    public ExpenseApiResource(ExpenseApiService expenseApiService) {
        this.expenseApiService = expenseApiService;
    }

    @Override
    public ResponseEntity<?> postTransactions(ExpenseRequest expenseRequest) {
        LOGGER.info("RECEIVED Request for Saving Transactions :{} of count for phoneNumber :{}",
                expenseRequest.getTransactions().size() , expenseRequest.getPhoneNumber());
        expenseApiService.extractMessageDetails(expenseRequest);
        LOGGER.info("SENDING Response for request of transaction count :{} and phoneNumber :{}",
                expenseRequest.getTransactions().size() , expenseRequest.getPhoneNumber());
        return ResponseEntity.status(HttpStatus.OK).body("");
    }

    @Override
    public ResponseEntity<MessageTransactions> getTransactions(String phoneNumber, String referenceNo,
                                                               String fromDate, String toDate, String category,
                                                               String transactionMode, String pageNo,
                                                               String pageCount , Boolean info) {

        LOGGER.info("RECEIVED Request for fetching transactions based on phoneNumber : {}, referenceNo : {} " +
                ",fromDate :{} , toDate : {} , category :{} , pageNo :{} , pageCount :{}",
                phoneNumber,referenceNo,fromDate,toDate,category,pageNo,pageCount);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(expenseApiService.getTransactions(phoneNumber,referenceNo,fromDate,toDate,
                        category,transactionMode,pageNo,pageCount,info));
    }

    @Override
    public ResponseEntity<MessageTransactions> getLastTransactions(String phoneNumber, String transactionMode,String value) {

        LOGGER.info("RECEIVED Request for fetching last {} transactions based on phoneNumber : {}",value,phoneNumber);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(expenseApiService.getLastTransactions(phoneNumber,transactionMode,value));
    }

    @Override
    public ResponseEntity<?> postTransaction(SingleExpenseRequest expenseRequest) {
        LOGGER.info("RECEIVED Request for Saving Transaction for phoneNumber :{}",
                expenseRequest.getPhoneNumber());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(expenseApiService.postSingleTransaction(expenseRequest));
    }
}
