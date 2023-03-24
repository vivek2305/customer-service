package com.aern.customerservice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "STREAK_DETAILS")
public class StreakEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "streak_days")
    private int streakDays;
    @Column(name = "streak_points")
    private Long points;
    @Column(name = "phone_number")
    private String phoneNumber;
    @Column(name = "last_updated_date")
    private LocalDate lastUpdatedDate;
}
