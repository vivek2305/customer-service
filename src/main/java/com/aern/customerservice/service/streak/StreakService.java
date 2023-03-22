package com.aern.customerservice.service.streak;

import com.aern.customerservice.entity.StreakEntity;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.repository.StreakRepository;
import com.aern.customerservice.service.reward.RewardService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class StreakService {

    private final StreakRepository streakRepository;
    private final RewardService rewardService;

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
        }else  {
            streakEntity.setStreakDays(1+streakEntity.getStreakDays());
            if (streakEntity.getStreakDays() > 0 && streakEntity.getStreakDays() <= 5) {
                streakEntity.setPoints(streakEntity.getPoints() + 20);
            } else if (streakEntity.getStreakDays() > 5 && streakEntity.getStreakDays() <= 10) {
                streakEntity.setPoints(streakEntity.getPoints() + 40);
            } else if (streakEntity.getStreakDays() > 10 && streakEntity.getStreakDays() <=15) {
                streakEntity.setPoints(streakEntity.getPoints() + 80);
            } else if (streakEntity.getStreakDays() > 15 && streakEntity.getStreakDays() <= 50) {
                streakEntity.setPoints(streakEntity.getPoints() + 80);
            } else {
                streakEntity.setPoints(streakEntity.getPoints() + 50);
            }
            streakRepository.save(streakEntity);
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntity,streakDetail);
            if (streakEntity.getStreakDays() == 5 || streakDetail.getStreakDays() == 10 ||
                    streakDetail.getStreakDays() == 15 || streakDetail.getStreakDays() == 20 ||
                    streakDetail.getStreakDays() == 30 || streakDetail.getStreakDays() == 35 ||
                    streakDetail.getStreakDays() == 40 || streakDetail.getStreakDays() == 45 ||
                    streakDetail.getStreakDays() ==50) {
                rewardService.getRewards(streakEntity.getPhoneNumber());
            }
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
}
