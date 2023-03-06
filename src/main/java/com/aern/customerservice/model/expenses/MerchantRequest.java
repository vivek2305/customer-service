package com.aern.customerservice.model.expenses;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MerchantRequest {
    private String key;
    private String merchantName;
    private String categoryName;
}
