package com.aern.customerservice.service.reward;

import com.aern.customerservice.model.reward.RewardResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RewardsDeciderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RewardsDeciderService.class);

    private static final String BTR_LUCK = "Better Luck Next Time";
    private static final String CASH = "cash";

    private static final String COINS = "coins";
    private static final float FLOAT_HUNDRED = 100f;

    private int totalCallCount;
    static Map<String, Integer> counterMap = new HashMap<>();
    static Map<String, Double> processorMap = new HashMap<>();
    static Map<String, Double> configuredProcessorMap = new HashMap<>();
    @Value("${rewards.transaction.reset.count}")
    private String resetCount;
    @Value("${rewards.transaction.luck.percentage}")
    private String btrLuckPercentage;
    @Value("${rewards.transaction.cash.percentage}")
    private String cashPercentage;
    @Value("${rewards.transaction.coins.percentage}")
    private String coinsPercentage;
    @Autowired
    private AmountProviderService amountProviderService;

    @Autowired
    public RewardsDeciderService() {
        processorMap.put(CASH, 0.0);
        processorMap.put(BTR_LUCK, 0.0);
        processorMap.put(COINS, 0.0);

        counterMap.put(CASH, 0);
        counterMap.put(BTR_LUCK, 0);
        counterMap.put(COINS, 0);
    }

    public RewardResponse provideScratchCardDetails() {
        String reward, amount;
        RewardResponse rewardResponse = null;
        initializeConfigMap();
        reward = calculateAndSend(processorMap);
        try {
            if (reward.equals(BTR_LUCK)) {
                amount = BTR_LUCK;
                String scratchCardNo = UUID.randomUUID().toString();
                rewardResponse = RewardResponse.builder()
                        .rewardType("BTR_LUCK")
                        .status("ISSUED")
                        .rewardValue(amount)
                        .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                        .scratchCardNo(scratchCardNo).build();
            } else if (reward.equals(COINS)) {
                amount = "100";
                String scratchCardNo = UUID.randomUUID().toString();
                rewardResponse = RewardResponse.builder()
                        .rewardType("COINS")
                        .status("ISSUED")
                        .rewardValue(amount)
                        .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                        .scratchCardNo(scratchCardNo).build();
            } else {
                amount = amountProviderService.getRewardAmount();
                String scratchCardNo = UUID.randomUUID().toString();
                rewardResponse = RewardResponse.builder()
                        .rewardType("CASH")
                        .status("ISSUED")
                        .rewardValue(amount)
                        .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                        .scratchCardNo(scratchCardNo).build();
            }
        } finally {
            updateCounter(reward);
        }
        return rewardResponse;
    }

    private String getRandomCoins() {
        int[] array = {50, 51, 52, 53, 54, 55, 56, 57, 58, 59,
                60, 61, 62, 63, 64, 65, 66, 67, 68, 69,
                70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80};
        int rnd = new SecureRandom().nextInt(array.length);
        return String.valueOf(array[rnd]);
    }

    private void updateCounter(String result) {
        int counter = 1 + counterMap.get(result);
        counterMap.put(result, counter);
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
            processorMap.put(CASH, 0.0);
            processorMap.put(BTR_LUCK, 0.0);
            processorMap.put(COINS, 0.0);

            counterMap = new HashMap<>();
            counterMap.put(CASH, 0);
            counterMap.put(BTR_LUCK, 0);
            counterMap.put(COINS, 0);
        }
    }

    private double calculatePercentage(int processorCount, int totalCallCount) {
        return (float) processorCount / totalCallCount * FLOAT_HUNDRED;
    }

    private String calculateAndSend(Map<String, Double> processorMap) {
        Map.Entry<String, Double> minEntry = Collections.min(processorMap.entrySet(), Map.Entry.comparingByValue());
        if (processorMap.size() == 1 || minEntry.getValue() < configuredProcessorMap.get(minEntry.getKey())) {
            return minEntry.getKey();
        } else {
            Map<String, Double> processors;
            processors = processorMap.entrySet().stream()
                    .filter(processor -> !Objects.equals(processor.getKey(), minEntry.getKey()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            Map.Entry<String, Double> newEntry = Collections.min(processors.entrySet(), Map.Entry.comparingByValue());
            return newEntry.getKey();
        }
    }

    private void initializeConfigMap() {
        configuredProcessorMap.put(CASH, Double.parseDouble(cashPercentage));
        configuredProcessorMap.put(BTR_LUCK, Double.parseDouble(btrLuckPercentage));
        configuredProcessorMap.put(COINS, Double.parseDouble(coinsPercentage));
    }

}
