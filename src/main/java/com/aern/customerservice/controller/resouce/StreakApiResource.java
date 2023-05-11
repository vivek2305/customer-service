package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.StreakApi;
import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.model.streak.StreakInfo;
import com.aern.customerservice.service.cumulative.CustomerRewardStreakService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class StreakApiResource implements StreakApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(StreakApiResource.class);
    private final CustomerRewardStreakService customerRewardStreakService;

    private static final List<StreakInfo> streakInfoOld = Arrays.asList(
            new StreakInfo("0-5 days","20 Points Each day"),
            new StreakInfo("6-10 days","40 Points Each day"),
            new StreakInfo("11-50 days","80 Points Each day"),
            new StreakInfo("After 50 days","50 Points Each day")
    );

    private static final List<StreakInfo> streakInfo = Arrays.asList(
            new StreakInfo("0-20 days","Scratch card Each day"),
            new StreakInfo("21-25 days","20 Points Each day"),
            new StreakInfo("26-30 days","40 Points Each day"),
            new StreakInfo("After 30 days","80 Points Each day")
    );

    public StreakApiResource(CustomerRewardStreakService customerRewardStreakService) {
        this.customerRewardStreakService = customerRewardStreakService;
    }


    @Override
    public ResponseEntity<StreakDetail> addStreak(StreakDetail streakDetail) {
        LOGGER.info("RECEIVED : Request for adding streak for :{}",streakDetail.getPhoneNumber());
        StreakDetail streakDetail1 =
                customerRewardStreakService.addStreakPoints(streakDetail.getPhoneNumber());
        return ResponseEntity.status(HttpStatus.OK)
                .body(streakDetail1);
    }

    @Override
    public ResponseEntity<List<StreakInfo>> streakInfo() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(streakInfo);
    }

    @Override
    public ResponseEntity<StreakDetail> getStreakDetails(String phoneNumber) {
        StreakDetail streakDetail = customerRewardStreakService.getStreakInfo(phoneNumber);
        return ResponseEntity.status(HttpStatus.OK).body(streakDetail);
    }
}
