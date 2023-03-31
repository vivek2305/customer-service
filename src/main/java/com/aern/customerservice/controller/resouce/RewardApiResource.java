package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.RewardApi;
import com.aern.customerservice.model.reward.RedeemDetails;
import com.aern.customerservice.model.reward.RewardResponse;
import com.aern.customerservice.service.cumulative.CustomerRewardStreakService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RewardApiResource implements RewardApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(RewardApiResource.class);
    private final CustomerRewardStreakService rewardService;

    public RewardApiResource(CustomerRewardStreakService rewardService) {
        this.rewardService = rewardService;
    }

    @Override
    public ResponseEntity<RewardResponse> getScratchReward(String phoneNumber) {
        LOGGER.info("RECEIVED : Request or getting scratch card for %s",phoneNumber);
        RewardResponse rewardResponse = rewardService.getRewards(phoneNumber);
        return ResponseEntity.status(HttpStatus.OK)
                .body(rewardResponse);
    }

    @Override
    public ResponseEntity<?> reedeemScratchCard(RedeemDetails redeemDetails) {
        LOGGER.info("RECEIVED : Request or getting scratch card : %s",redeemDetails.getScratchCardNumber());
        rewardService.redeemScratchCard(redeemDetails);
        return ResponseEntity.status(HttpStatus.OK).body("");
    }

    @Override
    public ResponseEntity<List<RewardResponse>> getRewards(String phoneNumber) {
        List<RewardResponse> rewardResponses = rewardService.fetchAllRewards(phoneNumber);
        return ResponseEntity.status(HttpStatus.OK)
                .body(rewardResponses);
    }

}
