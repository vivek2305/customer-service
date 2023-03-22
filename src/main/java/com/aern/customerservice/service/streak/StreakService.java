package com.aern.customerservice.service.streak;

import com.aern.customerservice.entity.StreakEntity;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.repository.StreakRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class StreakService {

    private final StreakRepository streakRepository;

    public StreakService(StreakRepository streakRepository) {
        this.streakRepository = streakRepository;
    }

    public StreakDetail addStreakPoints(String phoneNumber , Long points) {
        StreakEntity streakEntity = streakRepository.findByPhoneNumber(phoneNumber);
        if (streakEntity == null) {
            StreakEntity streakEntity1 = new StreakEntity();
            streakEntity1.setStreakDays(1);
            streakEntity1.setPoints(200L);
            streakEntity1.setPhoneNumber(phoneNumber);
            streakRepository.save(streakEntity1);
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntity1,streakDetail);
            return streakDetail;
        }else {
            streakEntity.setStreakDays(1+streakEntity.getStreakDays());
            streakEntity.setPoints(streakEntity.getPoints() + points);
            streakRepository.save(streakEntity);
            StreakDetail streakDetail = new StreakDetail();
            BeanUtils.copyProperties(streakEntity,streakDetail);
            return streakDetail;
        }
    }
    public StreakDetail getStreakInfo(String phoneNumber) {
        StreakEntity streakEntityList = streakRepository.findByPhoneNumber(phoneNumber);
        StreakDetail streakDetail = new StreakDetail();
        BeanUtils.copyProperties(streakEntityList,streakDetail);
        return streakDetail;
    }
}
