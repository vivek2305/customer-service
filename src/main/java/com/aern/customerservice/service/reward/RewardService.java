package com.aern.customerservice.service.reward;

import com.aern.customerservice.entity.RewardEntity;
import com.aern.customerservice.entity.ScratchCardEntity;
import com.aern.customerservice.exception.InvalidDataException;
import com.aern.customerservice.model.reward.RedeemDetails;
import com.aern.customerservice.model.reward.RewardResponse;
import com.aern.customerservice.repository.RewardRepository;
import com.aern.customerservice.repository.ScratchCardRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class RewardService {

    private final RewardRepository rewardRepository;
    private final ScratchCardRepository scratchCardRepository;
    private final RewardsDeciderService rewardsDeciderService;
    public RewardService(RewardRepository rewardRepository, ScratchCardRepository scratchCardRepository,
                         RewardsDeciderService rewardsDeciderService) {
        this.rewardRepository = rewardRepository;
        this.scratchCardRepository = scratchCardRepository;
        this.rewardsDeciderService = rewardsDeciderService;
    }

    public RewardResponse getRewards(String phoneNumber) {
        String scratchCardAmount = rewardsDeciderService.provideScratchCardAmount();
        String encryptedScratchCard =
                Base64.getEncoder().encodeToString(scratchCardAmount.getBytes(StandardCharsets.UTF_8));
        String scratchCardNo = UUID.randomUUID().toString();
        scratchCardRepository.save(ScratchCardEntity.builder()
                .scratchCardNum(scratchCardNo)
                        .phoneNumber(phoneNumber)
                        .encryptedCardValue(encryptedScratchCard)
                        .status("ISSUED")
                .scratchCardValue(scratchCardAmount).build());
        return RewardResponse.builder()
                .scratchCardNo(scratchCardNo)
                .enryptedReward(encryptedScratchCard)
                .build();
    }

    public void redeemScratchCard(RedeemDetails redeemDetails) {

        ScratchCardEntity scratchCardEntity =
                scratchCardRepository.findByScratchCardNum(redeemDetails.getScratchCardNumber());

        if (scratchCardEntity == null) {
            throw new InvalidDataException(
                    "Scratch card not found"+"%s",redeemDetails.getScratchCardNumber());
        }
        if (!scratchCardEntity.getStatus().equals("ISSUED")) {
            throw new InvalidDataException("Scratch card:"+"%s"+"is redeemed",
                    redeemDetails.getScratchCardNumber());
        }
        else if (Objects.nonNull(redeemDetails.getUpiId())){
            rewardRepository.save(
                    RewardEntity.builder()
                            .phoneNumber(redeemDetails.getPhoneNumber())
                            .redeemAmount(Double.parseDouble(scratchCardEntity.getScratchCardValue()))
                            .scratchCardNum(redeemDetails.getScratchCardNumber())
                            .upiId(redeemDetails.getUpiId())
                            .build()
            );
            scratchCardEntity.setStatus("REDEEM_REQUESTED");
        } else if (Objects.isNull(redeemDetails.getUpiId())) {
            scratchCardEntity.setStatus("REDEEMED");
        }
        scratchCardRepository.save(scratchCardEntity);
    }
    public List<RewardResponse> fetchAllRewards(String phoneNumber) {
        List<ScratchCardEntity> scratchCardEntities = scratchCardRepository.findByPhoneNumber(phoneNumber);
        List<RewardResponse> rewardResponses = new ArrayList<>();
        scratchCardEntities.forEach(p -> {
            RewardResponse rewardResponse = new RewardResponse();
            rewardResponse.setEnryptedReward(p.getEncryptedCardValue());
            rewardResponse.setScratchCardNo(p.getScratchCardNum());
            rewardResponse.setStatus(p.getStatus());
            rewardResponses.add(rewardResponse);
        });
        return rewardResponses;
    }
}