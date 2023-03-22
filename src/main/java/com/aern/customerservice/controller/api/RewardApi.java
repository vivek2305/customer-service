package com.aern.customerservice.controller.api;

import com.aern.customerservice.model.reward.RedeemDetails;
import com.aern.customerservice.model.reward.RewardResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;
import java.util.List;

@RequestMapping(path = "/api/v1/rewards")
public interface RewardApi {

    @PostMapping(path = "/{phoneNumber}")
    ResponseEntity<RewardResponse> getScratchReward(@PathVariable String phoneNumber);

    @PostMapping(path = "/redeem")
    ResponseEntity<?> reedeemScratchCard(@RequestBody @Valid RedeemDetails redeemDetails);

    @GetMapping(path = "/{phoneNumber}")
    ResponseEntity<List<RewardResponse>> getRewards(@PathVariable String phoneNumber);
}
