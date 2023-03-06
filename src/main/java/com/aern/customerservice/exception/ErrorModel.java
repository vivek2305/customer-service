package com.aern.customerservice.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class ErrorModel {

    private String developerMessage;
    private String userMessage;
    private int errorCode;
    private String moreInfo;
}
