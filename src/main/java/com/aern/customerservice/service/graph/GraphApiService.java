package com.aern.customerservice.service.graph;

import com.aern.customerservice.model.graph.GraphMessageData;
import com.aern.customerservice.model.graph.QueryResult;
import com.aern.customerservice.model.graph.TransactionStats;
import com.aern.customerservice.repository.GraphRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class GraphApiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GraphApiService.class);

    @Autowired
    private GraphRepository graphRepository;

    public List<GraphMessageData> getGraphDetails(String phoneNumber, Boolean byMonths, Boolean byYears,
                                                  Boolean byDays, Boolean by60Days, String transactionMode,
                                                  String date, Boolean byCategory) {

        List<GraphMessageData> graphMessageData = null;
        try {
            if (Objects.nonNull(byMonths) && byMonths) {
                graphMessageData = getGraphDetailsByMonths(phoneNumber, transactionMode);
            } else if (Objects.nonNull(byYears) && byYears) {
                graphMessageData = getGraphDetailsByYears(phoneNumber, transactionMode);
            } else if (Objects.nonNull(byDays) && byDays) {
                graphMessageData = getGraphDetailsByDays(phoneNumber, transactionMode);
            } else if (Objects.nonNull(by60Days) && by60Days) {
                graphMessageData = getGraphDetailsBy60Days(phoneNumber, transactionMode);
            } else if (Objects.nonNull(byCategory) && byCategory) {
                graphMessageData = getGraphDetailsByCategory(phoneNumber, transactionMode);
            }
        } catch (Exception ex) {
            LOGGER.error("exception while processing request:", ex);
        }
        return graphMessageData;
    }

    private List<GraphMessageData> getGraphDetailsByCategory(String phoneNumber, String transactionMode) {
        List<GraphMessageData> graphMessageData = new ArrayList<>();
        if (Objects.deepEquals(transactionMode, "DEBIT")) {
            List<Map<String, Object>> queryResults = graphRepository.queryByCategory(phoneNumber, transactionMode);
            for (Map<String, Object> expense : queryResults) {
                graphMessageData.add(GraphMessageData.builder()
                        .category(expense.get("category").toString())
                        .icon(expense.get("icon").toString())
                        .amount(Double.parseDouble(expense.get("totalAmount").toString()))
                        .build());
            }
        } else {
            List<Map<String, Object>> queryResults = graphRepository.queryByCategory(phoneNumber, transactionMode);
            for (Map<String, Object> expense : queryResults) {
                graphMessageData.add(GraphMessageData.builder()
                        .category(expense.get("category").toString())
                        .icon(expense.get("icon").toString())
                        .amount(Double.parseDouble(expense.get("totalAmount").toString()))
                        .build());
            }
        }
        return graphMessageData;
    }

    private List<GraphMessageData> getGraphDetailsBy60Days(String phoneNumber, String transactionMode) {
        List<Map<String, Object>> queryResults = graphRepository.queryBy60Days(phoneNumber, transactionMode);
        List<GraphMessageData> graphMessageData = new ArrayList<>();
        for (Map<String, Object> expense : queryResults) {
            graphMessageData.add(GraphMessageData.builder()
                    .month(expense.get("month").toString())
                    .year(expense.get("year").toString())
                    .date(LocalDate.parse(expense.get("date").toString()))
                    .amount(Double.parseDouble(expense.get("total_amount").toString()))
                    .build());
        }
        return graphMessageData;
    }

    private List<GraphMessageData> getGraphDetailsByDays(String phoneNumber, String transactionMode) {
        List<Map<String, Object>> queryResults = graphRepository.queryByDays(phoneNumber, transactionMode);
        List<GraphMessageData> graphMessageData = new ArrayList<>();
        for (Map<String, Object> expense : queryResults) {
            graphMessageData.add(GraphMessageData.builder()
                    .month(expense.get("month").toString())
                    .year(expense.get("year").toString())
                    .date(LocalDate.parse(expense.get("date").toString()))
                    .amount(Double.parseDouble(expense.get("total_amount").toString()))
                    .build());
        }
        return graphMessageData;
    }

    private List<GraphMessageData> getGraphDetailsByYears(String phoneNumber, String transactionMode) {
        List<QueryResult> queryResults = graphRepository.queryByYears(transactionMode, phoneNumber);
        List<GraphMessageData> graphMessageData = new ArrayList<>();
        Map<String, Double> map = new HashMap<>();
        for (QueryResult query : queryResults) {
            if (map.containsKey(query.getYear())) {
                double amount = map.get(query.getYear()) + query.getTotalAmount();
                map.put(query.getYear(), amount);
            } else {
                map.put(query.getYear(), query.getTotalAmount());
            }
        }
        for (Map.Entry<String, Double> maps : map.entrySet()) {
            graphMessageData.add(GraphMessageData.builder()
                    .year(maps.getKey())
                    .amount(maps.getValue())
                    .build());
        }
        return graphMessageData;
    }

    private List<GraphMessageData> getGraphDetailsByMonths(String phoneNumber, String transactionMode) {
        List<QueryResult> queryResults = graphRepository.queryByMonths(transactionMode, phoneNumber);
        List<GraphMessageData> graphMessageData = new ArrayList<>();
        queryResults
                .forEach(t -> graphMessageData.add(GraphMessageData.builder()
                        .year(t.getYear())
                        .month(t.getMonth())
                        .amount(t.getTotalAmount())
                        .build()));
        return graphMessageData;
    }

    public GraphMessageData getTransactionStats(String phoneNumber, String transactionMode) {
        TransactionStats stats = graphRepository.getExpTxnStats(phoneNumber,transactionMode);
        return GraphMessageData.builder()
                .maxAmount(stats.getMaxAmount())
                .minAmount(stats.getMinAmount())
                .avgAmount(stats.getAvgAmount()).build();
    }
}