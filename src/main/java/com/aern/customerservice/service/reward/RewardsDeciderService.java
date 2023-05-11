package com.aern.customerservice.service.reward;

import com.aern.customerservice.model.reward.RewardResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RewardsDeciderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RewardsDeciderService.class);

    private static final String BTR_LUCK = "Better Luck Next Time";
    private static final String CASH = "cash";

    private static final String COIN = "coin";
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
    @Value("${rewards.transaction.coin.percentage}")
    private String coinPercentage;
    @Autowired
    private AmountProviderService amountProviderService;

    @Autowired
    public RewardsDeciderService() {
//        processorMap.put(CASH, 0.0);
        processorMap.put(BTR_LUCK, 0.0);
        processorMap.put(COIN, 0.0);

//        counterMap.put(CASH, 0);
        counterMap.put(BTR_LUCK, 0);
        counterMap.put(COIN, 0);
    }

    /**
     * Will return cashback between Rs. 1 - 3
     * for 1 - 10 days.
     * @return
     */
    public RewardResponse getFirstTenDayReward() {
        final String amount = String.valueOf((int)(Math.random() * 3) + 1);
        return RewardResponse.builder()
                .rewardType("CASH")
                .status("ISSUED")
                .rewardValue(amount)
                .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                .scratchCardNo(UUID.randomUUID().toString()).build();
    }

    /**
     * Will toss between cashback and coins with
     * weighted Probability of 70:30 respectively
     * and return reward accordingly for 11 - 20 days
     *
     * @return
     */
    public RewardResponse getSecondTenDayReward() {
        final double random = Math.random() * 100; // generates a random value between 0-100
        if (random < 70) {
            return getFirstTenDayReward(); // 60% chance of getting cashback in the scratch ca
        } else {
            final String amount = getRandomCoins();
            final String scratchCardNo = UUID.randomUUID().toString();
            return RewardResponse.builder()
                    .rewardType("COINS")
                    .status("ISSUED")
                    .rewardValue(amount)
                    .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                    .scratchCardNo(scratchCardNo).build();
        }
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
            } else if (reward.equals(COIN)) {
                amount = "100";
                String scratchCardNo = UUID.randomUUID().toString();
                rewardResponse = RewardResponse.builder()
                        .rewardType("COIN")
                        .status("ISSUED")
                        .rewardValue(amount)
                        .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                        .scratchCardNo(scratchCardNo).build();
            } /* removing coins as this feature is removed currently*/
            /*else {
                amount = amountProviderService.getRewardAmount();
                String scratchCardNo = UUID.randomUUID().toString();
                rewardResponse = RewardResponse.builder()
                        .rewardType("CASH")
                        .status("ISSUED")
                        .rewardValue(amount)
                        .enryptedReward(Base64.getEncoder().encodeToString(amount.getBytes(StandardCharsets.UTF_8)))
                        .scratchCardNo(scratchCardNo).build();
            }*/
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
//            processorMap.put(CASH, 0.0);
            processorMap.put(BTR_LUCK, 0.0);
            processorMap.put(COIN, 0.0);

            counterMap = new HashMap<>();
//            counterMap.put(CASH, 0);
            counterMap.put(BTR_LUCK, 0);
            counterMap.put(COIN, 0);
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
//        configuredProcessorMap.put(CASH, Double.parseDouble(cashPercentage));
        configuredProcessorMap.put(BTR_LUCK, Double.parseDouble(btrLuckPercentage));
        configuredProcessorMap.put(COIN, Double.parseDouble(coinPercentage));
    }

}
