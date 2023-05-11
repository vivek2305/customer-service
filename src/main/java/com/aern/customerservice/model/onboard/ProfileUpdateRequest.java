package com.aern.customerservice.model.onboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProfileUpdateRequest {

    @NotBlank(message = "full name cannot be blank")
    private String fullName;
    @NotBlank(message = "dob cannot be blank")
    private String dateOfBirth;
    @NotBlank(message = "email cannot be blank")
    @Email(message = "invalid email provided")
    private String emailId;
    @NotBlank(message = "gender cannot be blank")
    private String gender;
    private String referralId;
    private String deviceId;
    private String upiId;

}