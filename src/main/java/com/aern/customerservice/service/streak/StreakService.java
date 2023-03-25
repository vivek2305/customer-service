package com.aern.customerservice.service.streak;

import com.aern.customerservice.entity.StreakEntity;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.repository.StreakRepository;
import com.aern.customerservice.service.reward.RewardService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class StreakService {
    private final StreakRepository streakRepository;
    private final RewardService rewardService;

    private static final Long TWENTY = 20L;
    private static final Long FORTY = 40L;
    private static final Long FIFTY = 50L;
    private static final Long EIGHTY = 80L;
    public StreakService(StreakRepository streakRepository, RewardService rewardService) {
        this.streakRepository = streakRepository;
        this.rewardService = rewardService;
    }

    public StreakDetail addStreakPoints(String phoneNumber) {
        StreakEntity streakEntity = streakRepository.findByPhoneNumber(phoneNumber);
        if (streakEntity == null) {
            StreakEntity streakEntity1 = new StreakEntity();
            streakEntity1.setStreakDays(0);
            streakEntity1.setPoints(200L);
            streakEntity1.setPhoneNumber(phoneNumber);
            streakRepository.save(streakEntity1);
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntity1,streakDetail);
            return streakDetail;
        }else {
            if (streakRepository.existsByLastUpdatedDate(LocalDate.now())) {
                StreakEntity streakEntity1 = streakRepository.findByPhoneNumber(phoneNumber);
                return StreakDetail.builder().points(streakEntity1.getPoints())
                        .streakDays(streakEntity1.getStreakDays()).phoneNumber(phoneNumber).build();
            } else {
                streakEntity.setStreakDays(1 + streakEntity.getStreakDays());
                streakEntity.setLastUpdatedDate(LocalDate.now());
                if (streakEntity.getStreakDays() >= 0 && streakEntity.getStreakDays() <= 5) {
                    streakEntity.setPoints( TWENTY + streakEntity.getPoints());
                } else if (streakEntity.getStreakDays() > 5 && streakEntity.getStreakDays() <= 10) {
                    streakEntity.setPoints(FORTY + streakEntity.getPoints());
                } else if (streakEntity.getStreakDays() > 10 && streakEntity.getStreakDays() <= 50) {
                    streakEntity.setPoints(EIGHTY + streakEntity.getPoints());
                } else {
                    streakEntity.setPoints(FIFTY + streakEntity.getPoints());
                }
            }
            streakRepository.save(streakEntity);
            if (streakEntity.getStreakDays() == 5 || streakEntity.getStreakDays() == 10
                    || streakEntity.getStreakDays() == 15 || streakEntity.getStreakDays() == 20
                    || streakEntity.getStreakDays() == 25 || streakEntity.getStreakDays() == 30
                    || streakEntity.getStreakDays() == 35 || streakEntity.getStreakDays() == 40
                    || streakEntity.getStreakDays() == 45 || streakEntity.getStreakDays() == 50) {
                rewardService.getRewards(phoneNumber);
            }
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntity,streakDetail);
            return streakDetail;
        }
    }
    public StreakDetail getStreakInfo(String phoneNumber) {
        StreakEntity streakEntityList = streakRepository.findByPhoneNumber(phoneNumber);
        if (streakEntityList == null) {
            return StreakDetail.builder().phoneNumber(phoneNumber).points(0L).build();
        }else {
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntityList,streakDetail);
            return streakDetail;
        }
    }

    public void addReferralChips(String phoneNumber) {
        StreakEntity streakEntity = streakRepository.findByPhoneNumber(phoneNumber);
        if (streakEntity == null) {
            StreakEntity streakEntity1 = new StreakEntity();
            streakEntity1.setPoints(100L);
            streakEntity1.setPhoneNumber(phoneNumber);
            streakRepository.save(streakEntity1);
        }else {
            streakEntity.setPoints(streakEntity.getPoints() + 100L);
            streakRepository.save(streakEntity);
        }
    }
}
