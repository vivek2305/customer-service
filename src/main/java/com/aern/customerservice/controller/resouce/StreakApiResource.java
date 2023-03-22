package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.StreakApi;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.service.streak.StreakService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StreakApiResource implements StreakApi {

    private final StreakService streakService;

    public StreakApiResource(StreakService streakService) {
        this.streakService = streakService;
    }

    @Override
    public ResponseEntity<StreakDetail> addStreak(StreakDetail streakDetail) {
        StreakDetail streakDetail1 =
                streakService.addStreakPoints(streakDetail.getPhoneNumber(),streakDetail.getPoints());
        return ResponseEntity.status(HttpStatus.OK)
                .body(streakDetail1);
    }

    @Override
    public ResponseEntity<StreakDetail> getStreakDetails(String phoneNumber) {
        StreakDetail streakDetail = streakService.getStreakInfo(phoneNumber);
        return ResponseEntity.status(HttpStatus.OK).body(streakDetail);
    }
}
