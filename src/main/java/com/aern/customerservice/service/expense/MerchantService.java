package com.aern.customerservice.service.expense;

import com.aern.customerservice.entity.MerchantEntity;
import com.aern.customerservice.model.expenses.MerchantRequest;
import com.aern.customerservice.repository.MerchantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MerchantService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MerchantService.class);

    private final MerchantRepository merchantRepository;

    public MerchantService(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }
    private final Map<String,MerchantEntity> map = new HashMap<>();

    @PostConstruct
    public void loadMerchantDetails(){
        List<MerchantEntity> merchantEntities = merchantRepository.findAll();
        for (MerchantEntity merchant : merchantEntities) {
            map.put(merchant.getKey(),merchant);
        }
    }
    public void addMerchants(List<MerchantRequest> merchantRequestList) {
        LOGGER.info("adding merchants to database");
        List<MerchantEntity> merchantEntities = new ArrayList<>();
        for (MerchantRequest merchantRequest : merchantRequestList) {
            merchantEntities.add(MerchantEntity.builder()
                    .key(merchantRequest.getKey())
                    .merchantName(merchantRequest.getMerchantName())
                    .categoryName(merchantRequest.getCategoryName()).build());
        }
        merchantRepository.saveAll(merchantEntities);
    }

    public String getMerchant(String value) {
        LOGGER.info("value received:{}",value);
        String merchant = map.get(value) == null ? value : map.get(value).getMerchantName();
        if (merchant.equals("upi")) {
            merchant = "UPI";
        } else if (merchant.contains("card")) {
            merchant = "CARD";
        }
        return merchant;
    }

    public String getCategory(String value) {
        LOGGER.info("value received :{}", value);
        String category = map.get(value) == null ? value : map.get(value).getCategoryName();
        return map.get(value) == null ? value : map.get(value).getCategoryName();
    }
}
