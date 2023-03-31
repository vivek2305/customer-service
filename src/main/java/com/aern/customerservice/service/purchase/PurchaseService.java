package com.aern.customerservice.service.purchase;

import com.aern.customerservice.entity.ScratchCardEntity;
import com.aern.customerservice.exception.InvalidDataException;
import com.aern.customerservice.model.purchase.PurchaseDetails;
import com.aern.customerservice.model.reward.RewardResponse;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.service.cumulative.CustomerRewardStreakService;
import org.springframework.stereotype.Service;

@Service
public class PurchaseService {

    private final CustomerRewardStreakService customerRewardStreakService;

    private final PurchaseRewardService purchaseRewardService;

    public PurchaseService(CustomerRewardStreakService customerRewardStreakService,
                           PurchaseRewardService purchaseRewardService) {
        this.customerRewardStreakService = customerRewardStreakService;
        this.purchaseRewardService = purchaseRewardService;
    }

    public RewardResponse getPurchaseCard(PurchaseDetails purchaseDetails) {
        StreakDetail streakDetail = customerRewardStreakService.getStreakInfo(purchaseDetails.getPhoneNumber());
        if (streakDetail.getPoints() < Long.parseLong(purchaseDetails.getPoints())) {
            throw new InvalidDataException("insufficient coins");
        }
        if (!purchaseDetails.getPoints().equals("500")) {
            throw new InvalidDataException("redeem coins should be 500");
        }
        RewardResponse rewardResponse = purchaseRewardService.purchaseReward();
        ScratchCardEntity entity = ScratchCardEntity.builder()
                .scratchCardNum(rewardResponse.getScratchCardNo())
                .phoneNumber(purchaseDetails.getPhoneNumber())
                .encryptedCardValue(rewardResponse.getEnryptedReward())
                .scratchCardValue(rewardResponse.getRewardValue())
                .rewardType(rewardResponse.getRewardType())
                .status("ISSUED").build();
        customerRewardStreakService.saveScratchCardDetails(entity);
        customerRewardStreakService.updatePoints(purchaseDetails.getPhoneNumber(),purchaseDetails.getPoints());
        return rewardResponse;
    }
}
