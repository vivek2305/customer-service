package com.aern.customerservice.model.reward;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RedeemDetails {

    @NotBlank(message = "phoneNumber cannot be blank")
    private String phoneNumber;
    @NotBlank(message = "scratch card Num cannot be blank")
    private String scratchCardNumber;
    @NotBlank(message = "upi id annot be blank")
    private String upiId;
    private String scratchCardEncryptedValue;

}
