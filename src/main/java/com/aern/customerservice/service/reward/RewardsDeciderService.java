package com.aern.customerservice.service.reward;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RewardsDeciderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RewardsDeciderService.class);

    private static final String BTR_LUCK = "Better Luck Next Time";
    private static final String AMOUNT = "amount";
    private static final float FLOAT_HUNDRED = 100f;

    private int totalCallCount;
    static Map<String,Integer> counterMap = new HashMap<>();
    static Map<String , Double> processorMap = new HashMap<>();
    static Map<String , Double> configuredProcessorMap = new HashMap<>();
    @Value("${rewards.transaction.reset.count}")
    private String resetCount;
    @Value("${rewards.transaction.luck.percentage}")
    private String btrLuckPercentage;
    @Value("${rewards.transaction.amount.percentage}")
    private String amountPercentage;
    @Autowired
    private AmountProviderService amountProviderService;

    @Autowired
    public RewardsDeciderService(){
        processorMap.put(AMOUNT,0.0);
        processorMap.put(BTR_LUCK,0.0);

        counterMap.put(AMOUNT,0);
        counterMap.put(BTR_LUCK,0);
    }

    public String provideScratchCardAmount(){
        String reward,amount;
        initializeConfigMap();
        reward = calculateAndSend(processorMap);
        try {
            if (reward.equals(BTR_LUCK)) {
                amount = BTR_LUCK;
            }else {
                amount = amountProviderService.getRewardAmount();
            }
        } finally {
            updateCounter(reward);
        }
        return amount;
    }

    private void updateCounter(String result) {
        int counter = 1 + counterMap.get(result);
        counterMap.put(result,counter);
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
        if (totalCallCount > Double.parseDouble(resetCount)) {
            LOGGER.info("processorMap and counterMap has been reset");
            processorMap = new HashMap<>();
            processorMap.put(AMOUNT,0.0);
            processorMap.put(BTR_LUCK,0.0);

            counterMap = new HashMap<>();
            counterMap.put(AMOUNT,0);
            counterMap.put(BTR_LUCK,0);
        }
    }

    private double calculatePercentage(int processorCount, int totalCallCount) {
        return (float) processorCount / totalCallCount * FLOAT_HUNDRED;
    }

    private String calculateAndSend(Map<String, Double> processorMap) {
        Map.Entry<String,Double> minEntry = Collections.min(processorMap.entrySet(),Map.Entry.comparingByValue());
        if (processorMap.size() == 1 || minEntry.getValue() < configuredProcessorMap.get(minEntry.getKey())) {
            return minEntry.getKey();
        }else {
            Map<String,Double> processors;
            processors = processorMap.entrySet().stream()
                    .filter(processor -> !Objects.equals(processor.getKey(), minEntry.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey,Map.Entry::getValue));
            Map.Entry<String,Double> newEntry = Collections.min(processors.entrySet(),Map.Entry.comparingByValue());
            return newEntry.getKey();
        }
    }

    private void initializeConfigMap() {
        configuredProcessorMap.put(AMOUNT,Double.parseDouble(amountPercentage));
        configuredProcessorMap.put(BTR_LUCK,Double.parseDouble(btrLuckPercentage));
    }

}
