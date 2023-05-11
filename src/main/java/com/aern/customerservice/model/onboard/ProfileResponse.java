package com.aern.customerservice.model.onboard;

import com.aern.customerservice.enums.Gender;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProfileResponse {

    private String phoneNumber;
    private String fullName;
    private String dateOfBirth;
    private Gender gender;
    private String emailId;
    private String referralId;
    private String deviceId;
    private String upiId;

}