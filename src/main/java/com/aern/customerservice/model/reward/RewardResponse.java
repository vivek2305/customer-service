package com.aern.customerservice.model.reward;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RewardResponse {

    private String enryptedReward;
    private String scratchCardNo;
    private String status;
    private String rewardType;
    private String rewardValue;

}
