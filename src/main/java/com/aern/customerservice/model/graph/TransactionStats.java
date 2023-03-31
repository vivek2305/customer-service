package com.aern.customerservice.model.graph;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionStats {

    private Double minAmount;
    private Double maxAmount;
    private Double avgAmount;
}
