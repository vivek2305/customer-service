package com.aern.customerservice.controller.api;

import com.aern.customerservice.model.streak.StreakDetail;
import com.aern.customerservice.model.streak.StreakInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;
import java.util.List;

@RequestMapping(path = "/api/v1/streak")
public interface StreakApi {

    @PostMapping
    ResponseEntity<StreakDetail> addStreak(@RequestBody @Valid StreakDetail streakDetail);

    @GetMapping
    ResponseEntity<List<StreakInfo>> streakInfo();

    @GetMapping(path = "/{phoneNumber}")
    ResponseEntity<StreakDetail> getStreakDetails(@PathVariable String phoneNumber);
}
