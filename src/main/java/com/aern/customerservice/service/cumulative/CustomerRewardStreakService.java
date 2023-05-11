package com.aern.customerservice.service.cumulative;

import com.aern.customerservice.entity.RewardEntity;
import com.aern.customerservice.entity.ScratchCardEntity;
import com.aern.customerservice.entity.StreakEntity;
import com.aern.customerservice.exception.InvalidDataException;
import com.aern.customerservice.model.reward.RedeemDetails;
import com.aern.customerservice.model.reward.RewardResponse;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.repository.RewardRepository;
import com.aern.customerservice.repository.ScratchCardRepository;
import com.aern.customerservice.repository.StreakRepository;
import com.aern.customerservice.service.reward.RewardsDeciderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class CustomerRewardStreakService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerRewardStreakService.class);
    private final StreakRepository streakRepository;
    private final RewardRepository rewardRepository;
    private final ScratchCardRepository scratchCardRepository;
    private final RewardsDeciderService rewardsDeciderService;
    private static final Long TWENTY = 20L;
    private static final Long FORTY = 40L;
    private static final Long EIGHTY = 80L;

    private static final String BTR_LUCK = "BTR_LUCK";
    private static final String CASH = "CASH";
    private static final String COINS = "coins";

    public CustomerRewardStreakService(StreakRepository streakRepository,
                                       RewardRepository rewardRepository,
                                       ScratchCardRepository scratchCardRepository,
                                       RewardsDeciderService rewardsDeciderService) {
        this.streakRepository = streakRepository;
        this.rewardRepository = rewardRepository;
        this.scratchCardRepository = scratchCardRepository;
        this.rewardsDeciderService = rewardsDeciderService;
    }

    public void addRewardPoints(String phoneNumber, String chips) {
        LOGGER.info("START: adding reward points for phoneNumber :{} , coins :{}", phoneNumber, chips);
        StreakEntity streakEntity = streakRepository.findByPhoneNumber(phoneNumber);
        if (Objects.nonNull(streakEntity)) {
            streakEntity.setPoints(streakEntity.getPoints() + Long.parseLong(chips));
            streakRepository.save(streakEntity);
        } else {
            streakRepository.save(StreakEntity.builder().points(Long.valueOf(chips)).phoneNumber(phoneNumber).build());
        }
    }

    public StreakDetail addStreakPoints(String phoneNumber) {
        LOGGER.info("adding streak for phoneNumber : {}", phoneNumber);
        StreakEntity streakEntity = streakRepository.findByPhoneNumber(phoneNumber);
        if (Objects.isNull(streakEntity)) {
            StreakEntity newStreakEntity = StreakEntity.builder()
                    .streakDays(1)
                    .phoneNumber(phoneNumber).points(220L).lastUpdatedDate(LocalDate.now()).build();
            streakRepository.save(newStreakEntity);
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(newStreakEntity, streakDetail);
            return streakDetail;
        } else {
            if (streakRepository.existsByLastUpdatedDateAndPhoneNumber(LocalDate.now(), phoneNumber)) {
                LOGGER.info("Data exists so returning the same existing data for :{}",phoneNumber);
                StreakEntity streakEntity1 = streakRepository.findByPhoneNumber(phoneNumber);
                return StreakDetail.builder().streakDays(streakEntity1.getStreakDays()).phoneNumber(phoneNumber)
                        .lastUpdatedDate(streakEntity1.getLastUpdatedDate())
                        .points(streakEntity1.getPoints()).build();
            } else {
                LOGGER.info("updating streak for :{}",phoneNumber);
                streakEntity.setStreakDays(1 + streakEntity.getStreakDays());
                streakEntity.setLastUpdatedDate(LocalDate.now());
                if(streakEntity.getStreakDays() > 0 && streakEntity.getStreakDays() <= 10) {
                    getMonetoryRewards(phoneNumber, streakEntity.getStreakDays());
                } else if (streakEntity.getStreakDays() > 10 && streakEntity.getStreakDays() <= 20){
                    getMonetoryRewards(phoneNumber, streakEntity.getStreakDays());
                } else if (streakEntity.getStreakDays() > 20 && streakEntity.getStreakDays() <= 25) {
                    streakEntity.setPoints(TWENTY + streakEntity.getPoints());
                } else if (streakEntity.getStreakDays() > 25 && streakEntity.getStreakDays() <= 30) {
                    streakEntity.setPoints(FORTY + streakEntity.getPoints());
                } else {
                    streakEntity.setPoints(EIGHTY + streakEntity.getPoints());
                }
            }
            streakRepository.save(streakEntity);
            if (streakEntity.getStreakDays() > 20 && streakEntity.getStreakDays() % 5 == 0) {
                getRewards(phoneNumber);
            }
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntity, streakDetail);
            return streakDetail;
        }
    }

    public RewardResponse getRewards(String phoneNumber) {
        LOGGER.info("getting rewards for phoneNumber:{}",phoneNumber);
        RewardResponse rewardResponse = rewardsDeciderService.provideScratchCardDetails();
        scratchCardRepository.save(ScratchCardEntity.builder()
                .scratchCardNum(rewardResponse.getScratchCardNo())
                .phoneNumber(phoneNumber)
                .encryptedCardValue(rewardResponse.getEnryptedReward())
                .scratchCardValue(rewardResponse.getRewardValue())
                .rewardType(rewardResponse.getRewardType())
                .status("ISSUED").build());
        rewardResponse.setRewardValue("");
        return rewardResponse;
    }

    public RewardResponse getMonetoryRewards(final String phoneNumber, final int streakDay) {
        LOGGER.info("Get monetory rewards for 1-20 days for phoneNumber:{}",phoneNumber);
        RewardResponse rewardResponse = new RewardResponse();
        if(streakDay <= 10) {
            rewardResponse = rewardsDeciderService.getFirstTenDayReward();
        } else {
            rewardResponse = rewardsDeciderService.getSecondTenDayReward();
        }
        scratchCardRepository.save(ScratchCardEntity.builder()
                .scratchCardNum(rewardResponse.getScratchCardNo())
                .phoneNumber(phoneNumber)
                .encryptedCardValue(rewardResponse.getEnryptedReward())
                .scratchCardValue(rewardResponse.getRewardValue())
                .rewardType(rewardResponse.getRewardType())
                .status("ISSUED").build());
        rewardResponse.setRewardValue("");
        return rewardResponse;
    }

    public void redeemScratchCard(RedeemDetails redeemDetails) {
        LOGGER.info("redeem scratch card for :{} for card no :{}",redeemDetails.getPhoneNumber()
                , redeemDetails.getScratchCardNumber());
        ScratchCardEntity scratchCardEntity =
                scratchCardRepository.findByScratchCardNum(redeemDetails.getScratchCardNumber());
        if (scratchCardEntity == null) {
            throw new InvalidDataException(
                    String.format("could not find any scratch card :%s",redeemDetails.getScratchCardNumber()));
        }
        if (!scratchCardEntity.getStatus().equals("ISSUED")) {
            throw new InvalidDataException(
                    String.format("scratch card is already in redeemed :%s",redeemDetails.getScratchCardNumber()));
        } else if (BTR_LUCK.equals(scratchCardEntity.getRewardType())) {
            scratchCardEntity.setStatus("REDEEMED");
        } else if (COINS.equals(scratchCardEntity.getRewardType())) {
            addRewardPoints(scratchCardEntity.getPhoneNumber(),scratchCardEntity.getScratchCardValue());
            scratchCardEntity.setStatus("REDEEMED");
        } else if (CASH.equals(scratchCardEntity.getRewardType())) {
            LOGGER.info("saving redeem details for card no:{}", redeemDetails.getScratchCardNumber());
            rewardRepository.save(
                    RewardEntity.builder()
                            .phoneNumber(redeemDetails.getPhoneNumber())
                            .redeemAmount(Double.parseDouble(scratchCardEntity.getScratchCardValue()))
                            .scratchCardNum(redeemDetails.getScratchCardNumber())
                            .upiId(redeemDetails.getUpiId())
                            .build()
            );
            scratchCardEntity.setStatus("REDEEM_REQUESTED");
        }
        scratchCardRepository.save(scratchCardEntity);
    }

    public StreakDetail getStreakInfo(String phoneNumber) {
        StreakEntity streakEntityList = streakRepository.findByPhoneNumber(phoneNumber);
        if (streakEntityList == null) {
            return StreakDetail.builder().phoneNumber(phoneNumber).points(0L).build();
        } else {
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntityList, streakDetail);
            return streakDetail;
        }
    }
    public List<RewardResponse> fetchAllRewards(String phoneNumber) {
        List<ScratchCardEntity> scratchCardEntities = scratchCardRepository.findByPhoneNumber(phoneNumber);
        List<RewardResponse> rewardResponses = new ArrayList<>();
        scratchCardEntities.forEach(p -> {
            RewardResponse rewardResponse = new RewardResponse();
            rewardResponse.setEnryptedReward(p.getEncryptedCardValue());
            rewardResponse.setScratchCardNo(p.getScratchCardNum());
            rewardResponse.setStatus(p.getStatus());
            rewardResponse.setRewardType(p.getRewardType());
            rewardResponses.add(rewardResponse);
        });
        return rewardResponses;
    }

    public void saveScratchCardDetails(ScratchCardEntity entity) {
        scratchCardRepository.save(entity);
    }

    public void updatePoints(String phoneNumber, String points) {
        StreakEntity streakEntity = streakRepository.findByPhoneNumber(phoneNumber);
        if (streakEntity == null) {
            throw new InvalidDataException(String.format("invalid phone number : %s", phoneNumber));
        } else {
            streakEntity.setPoints(streakEntity.getPoints() - Long.parseLong(points));
        }
        streakRepository.save(streakEntity);
    }
}