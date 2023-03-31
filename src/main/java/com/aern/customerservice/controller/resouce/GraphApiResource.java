package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.GraphApi;
import com.aern.customerservice.model.graph.GraphMessageData;
import com.aern.customerservice.service.graph.GraphApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GraphApiResource implements GraphApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(GraphApiResource.class);

    private final GraphApiService graphApiService;

    public GraphApiResource(GraphApiService graphApiService) {
        this.graphApiService = graphApiService;
    }

    @Override
    public ResponseEntity<List<GraphMessageData>> getGraphDetails(String phoneNumber, Boolean byMonths,
                                                                  Boolean byYears, Boolean byDays, Boolean by60Days,
                                                                  String transactionMode, String date,
                                                                  Boolean byCategory) {
        LOGGER.info("Fetching graph details using phoneNumber :{} , byMonths :{} , byYears :{} ,byDays :{} " +
                ",by60Days :{} , transactionMode :{} , date :{}", phoneNumber,byMonths,byYears,byDays,by60Days,
                transactionMode,date);
        return ResponseEntity.status(HttpStatus.OK)
                .body(graphApiService.getGraphDetails(phoneNumber,byMonths,byYears,byDays,by60Days
                        ,transactionMode,date,byCategory));
    }

    @Override
    public ResponseEntity<GraphMessageData> getAmountInformation(String phoneNumber , String transactionMode) {
        LOGGER.info("Fetching min amount & max Amount for :{} , transactionMode :{}",phoneNumber,transactionMode);
        return ResponseEntity.status(HttpStatus.OK)
                .body(graphApiService.getTransactionStats(phoneNumber,transactionMode));
    }
}
