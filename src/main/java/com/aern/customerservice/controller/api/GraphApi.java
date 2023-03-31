package com.aern.customerservice.controller.api;

import com.aern.customerservice.model.graph.GraphMessageData;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RequestMapping(path = "/api/v1/graphs")
public interface GraphApi {

    @GetMapping(path = "/{phoneNumber}")
    @Parameters({
            @Parameter(name = "byMonths" , in = ParameterIn.QUERY,
                    description = "Accepts True/False if data needs to be retrieved by Last 12 Months"),
            @Parameter(name = "byYears" , in = ParameterIn.QUERY ,
                    description = "Accepts True/False if data needs to be retrieved by Last 5 Years"),
            @Parameter(name = "byDays" ,in = ParameterIn.QUERY,
                    description = "Accepts True/False if data needs to be retrieved by Last 7 Days"),
            @Parameter(name = "by60Days",in = ParameterIn.QUERY,
                    description = "Accepts True/False if data needs to be retrieved by Last 60 Days"),
            @Parameter(name = "transactionMode" , description = "Accepts CREDIT/DEBIT" , in = ParameterIn.QUERY),
            @Parameter(name = "date" , description = "provide to Date helps for doing the above checks",
                    in = ParameterIn.QUERY)
    })
    ResponseEntity<List<GraphMessageData>> getGraphDetails(@PathVariable String phoneNumber,
                                                           @RequestParam(required = false) Boolean byMonths,
                                                           @RequestParam(required = false) Boolean byYears,
                                                           @RequestParam(required = false) Boolean byDays,
                                                           @RequestParam(required = false) Boolean by60Days,
                                                           @RequestParam(required = false) String transactionMode,
                                                           @RequestParam(required = false) String date,
                                                           @RequestParam(required = false) Boolean byCategory);

    @GetMapping(path = "/{phoneNumber}/{transactionMode}/stats")
    ResponseEntity<GraphMessageData> getAmountInformation(@PathVariable String phoneNumber,
                                                          @PathVariable String transactionMode);
}
