package com.aern.customerservice.service.reward;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AmountProviderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AmountProviderService.class);

    private static final String FOUR = "4";
    private static final String FIVE = "5";
    private static final String SIX = "6";
    private static final String SEVEN = "7";
    private static final String EIGHT = "8";
    private static final float FLOAT_HUNDERED = 100f;
    @Value("${rewards.amount.reset.value}")
    private int resetValue;
    @Value("${rewards.amount.provider.four}")
    private String FOUR_PERCENT;
    @Value("${rewards.amount.provider.five}")
    private String FIVE_PERCENT;
    @Value("${rewards.amount.provider.six}")
    private String SIX_PERCENT;
    @Value("${rewards.amount.provider.seveen}")
    private String SEVEN_PERCENT;
    @Value("${rewards.amount.provider.eight}")
    private String EIGHT_PERCENT;


    static Map<String, Integer> counterMap = new HashMap<>();
    static Map<String, Double> processorMap = new HashMap<>();
    static Map<String, Double> configuredProcessorMap = new HashMap<>();
    private int totalCallCount;

    public AmountProviderService() {

        counterMap.put(FOUR, 0);
        counterMap.put(FIVE, 0);
        counterMap.put(SIX, 0);
        counterMap.put(EIGHT, 0);
        counterMap.put(SEVEN, 0);

        processorMap.put(FOUR, 0.0);
        processorMap.put(FIVE, 0.0);
        processorMap.put(SIX, 0.0);
        processorMap.put(SEVEN, 0.0);
        processorMap.put(EIGHT, 0.0);
    }

    public String getRewardAmount() {
        String amount = String.valueOf(0);
        initializeConfigMap();
        try {
            amount = calculateAndGetAmount(processorMap);
        } finally {
            updateCounter(amount);
        }

        return amount;
    }

    private void updateCounter(String amount) {
        int counter = 1 + counterMap.get(String.valueOf(amount));
        counterMap.put(amount, counter);
        updatePercentage();
    }

    private void updatePercentage() {
        totalCallCount = counterMap.values().stream().mapToInt(Integer::intValue).sum();
        processorMap.entrySet().forEach(p -> {
            int processorCount = counterMap.get(p.getKey());
            p.setValue(calculatePercentage(processorCount, totalCallCount));
        });
        resetCounterMap(totalCallCount);
    }

    private void resetCounterMap(int totalCallCount) {
        if (totalCallCount > resetValue) {
            LOGGER.info("processorMap and counterMap has been reset");
            counterMap = new HashMap<>();
            counterMap.put(FOUR, 0);
            counterMap.put(FIVE, 0);
            counterMap.put(SIX, 0);
            counterMap.put(SEVEN, 0);
            counterMap.put(EIGHT, 0);

            processorMap = new HashMap<>();
            processorMap.put(FOUR, 0.0);
            processorMap.put(FIVE, 0.0);
            processorMap.put(SIX, 0.0);
            processorMap.put(SEVEN, 0.0);
            processorMap.put(EIGHT, 0.0);
        }
    }

    private double calculatePercentage(int processorCount, int totalCallCount) {
        return (float) processorCount / totalCallCount * FLOAT_HUNDERED;
    }

    private String calculateAndGetAmount(Map<String, Double> processorMap) {
        Map.Entry<String, Double> minEntry = Collections.min(processorMap.entrySet(), Map.Entry.comparingByValue());
        if (processorMap.size() == 1 || minEntry.getValue() < configuredProcessorMap.get(minEntry.getKey())) {
            return minEntry.getKey();
        } else {
            Map<String, Double> processors;
            processors = processorMap.entrySet().stream()
                    .filter(processor -> processor.getKey() != minEntry.getKey())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            Map.Entry<String, Double> newEntry = Collections.min(processorMap.entrySet(), Map.Entry.comparingByValue());
            return newEntry.getKey();
        }
    }

    private void initializeConfigMap() {
        LOGGER.info("Initializing config map");
        configuredProcessorMap.put(FOUR, Double.valueOf(FOUR_PERCENT));
        configuredProcessorMap.put(FIVE, Double.valueOf(FIVE_PERCENT));
        configuredProcessorMap.put(SIX, Double.valueOf(SIX_PERCENT));
        configuredProcessorMap.put(SEVEN, Double.valueOf(SEVEN_PERCENT));
        configuredProcessorMap.put(EIGHT, Double.valueOf(EIGHT_PERCENT));
    }
}
