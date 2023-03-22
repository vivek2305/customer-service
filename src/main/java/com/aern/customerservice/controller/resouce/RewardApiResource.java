package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.RewardApi;
import com.aern.customerservice.model.reward.RedeemDetails;
import com.aern.customerservice.model.reward.RewardResponse;
import com.aern.customerservice.service.reward.RewardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RewardApiResource implements RewardApi {

    private final RewardService rewardService;

    public RewardApiResource(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @Override
    public ResponseEntity<RewardResponse> getScratchReward(String phoneNumber) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(rewardService.getRewards(phoneNumber));
    }

    @Override
    public ResponseEntity<?> reedeemScratchCard(RedeemDetails redeemDetails) {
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
