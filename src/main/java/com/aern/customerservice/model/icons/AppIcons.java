package com.aern.customerservice.model.icons;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "mobile.app.category.icons")
public class AppIcons {

    private String wallet;
    private String education;
    private String food;
    private String grocery;
    private String others;
    private String refunds;
    private String salary;
    private String shopping;
    private String taxes;
    private String transfers;
    private String travel;
    private String utilities;
}
