package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.PurchaseApi;
import com.aern.customerservice.model.purchase.PurchaseDetails;
import com.aern.customerservice.service.purchase.PurchaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PurchaseController implements PurchaseApi {

    private static final Logger LOGGER = LoggerFactory.getLogger(PurchaseController.class);

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @Override
    public ResponseEntity<?> purchaseCards(PurchaseDetails purchaseDetails) {
        LOGGER.info("RECEIVED : Request for purchase of scratch card for :{}", purchaseDetails.getPhoneNumber());
        return ResponseEntity.status(HttpStatus.OK)
                .body(purchaseService.getPurchaseCard(purchaseDetails));
    }
}
