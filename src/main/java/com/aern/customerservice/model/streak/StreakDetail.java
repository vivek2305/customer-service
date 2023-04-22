package com.aern.customerservice.model.streak;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StreakDetail {

    @NotBlank(message = "phoneNumber cannot be blank")
    private String phoneNumber;
    private int streakDays;
    private Long points;
    private LocalDate lastUpdatedDate;
}
