package com.aern.customerservice.controller.api;

import com.aern.customerservice.model.expenses.ExpenseRequest;
import com.aern.customerservice.model.expenses.MessageTransactions;
import com.aern.customerservice.model.expenses.SingleExpenseRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

@RequestMapping(path = "/api/v1/expenses")
public interface ExpenseApi {

    @PostMapping(consumes = {"application/json"} , produces = {"application/json"})
    @Operation(description = "Api stores all the messages in the request after successfully filtering them" ,
            summary = "Save Transaction messages Only" ,security = @SecurityRequirement(name = "bearerAuth"))
    ResponseEntity<?> postTransactions(@RequestBody @Valid ExpenseRequest expenseRequest);

    @GetMapping(path = "/{phoneNumber}", produces = {"application/json"})
    @Parameters({
            @Parameter(required = true , name = "pageNo" , description = "pageNumber" , in = ParameterIn.QUERY),
            @Parameter(required = true , name = "pageCount" ,
                    description = "provide number of elements required in page" , in = ParameterIn.QUERY),
            @Parameter(name = "referenceNo" , description = "provide referenceNumber of an Expense"
                    , in = ParameterIn.QUERY),
            @Parameter(name = "category" , description = "provide the category of Expense", in = ParameterIn.QUERY),
            @Parameter(name = "transactionMode" , description = "transactionMode" , in = ParameterIn.QUERY),
            @Parameter(name = "fromDate" , description = "provide from date" , in = ParameterIn.QUERY),
            @Parameter(name = "toDate" , description = "provide to Date" , in = ParameterIn.QUERY)
    })
    ResponseEntity<MessageTransactions> getTransactions(@PathVariable String phoneNumber,
                                                        @RequestParam(required = false) String referenceNo,
                                                        @RequestParam(required = false) String fromDate,
                                                        @RequestParam(required = false) String toDate,
                                                        @RequestParam(required = false) String category,
                                                        @RequestParam(required = false) String transactionMode,
                                                        @RequestParam(required = false) String pageNo,
                                                        @RequestParam(required = false) String pageCount,
                                                        @RequestParam(required = false) Boolean info);

    @GetMapping(path = "/last-transactions/{phoneNumber}")
    ResponseEntity<MessageTransactions> getLastTransactions(@PathVariable String phoneNumber,
                                                            @RequestParam(required = true) String transactionMode,
                                                            @RequestParam(required = true) String value);

    @PostMapping(path = "/transaction" , consumes = {"application/json"} , produces = {"application/json"})
    ResponseEntity<?> postTransaction(@RequestBody @Valid SingleExpenseRequest expenseRequest);
}
