package com.aern.customerservice.model.purchase;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseDetails {

    @NotBlank(message = "phone number cannot be blank")
    private String phoneNumber;
    @NotBlank(message = "points cannot be blank")
    private String points;
}
