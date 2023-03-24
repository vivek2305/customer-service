package com.aern.customerservice.model.onboard;

import com.aern.customerservice.utils.RegexUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Getter
@Setter
@Builder
public class OTPRequest {

    @NotBlank(message = "Phone Number cannot be blank")
    @Pattern(regexp = RegexUtils.PHONE_REGEX , message = "Invalid Phone Number provided")
    private String phoneNumber;
    @NotBlank(message = "hash key cannot be blank")
    private String hashKey;
    private String referralId;
}
