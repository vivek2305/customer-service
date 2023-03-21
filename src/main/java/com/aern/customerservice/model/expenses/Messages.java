package com.aern.customerservice.model.expenses;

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
public class Messages {
    private String address;
    public String body;
    private Long date;

    public boolean filterTxn() {
        return (body.contains("offer") || body.contains("sale") || body.contains("discount")
                || body.contains("limited time") || body.contains("exclusive") || body.contains("loan")
                || body.contains("rewards") || body.contains("points") || body.contains("lifetime")
                || body.contains("due") || body.contains("hurry") || body.contains("generated")
                || body.contains("running") || body.contains("head") || body.contains("payable")
                || body.contains("energy") || body.contains("power") || body.contains("order")
                || body.contains("interest") || body.contains("activating") || body.contains("outstanding")
                || body.contains("register") || body.contains("reserved") || body.contains("code")
                || body.contains("otp") || body.contains("cashback") || body.contains("service")
                || body.contains("details") || body.contains("instant") || body.contains("appointment")
                || body.contains("business") || body.contains("lifestyle") || body.contains("win")
                || body.contains("society") || body.contains("plots") || body.contains("prize") ||body.contains("match")
                || body.contains("airport") || body.contains("property") || body.contains("investment")
                || body.contains("equipped") || body.contains("requesting") || body.contains("invest")
                || body.contains("migrated") || body.contains("network") || body.contains("awb")
                || body.contains("edition") || body.contains("admission") || body.contains("xstream")
                || body.contains("fiber") || body.contains("invoice") || body.contains("registration")
                || body.contains("instructions") || body.contains("homes") || body.contains("bhk") || body.contains("treat")
                || body.contains("locker") || body.contains("bookings") || body.contains("open") || body.contains("bonus")
                || body.contains("required") || body.contains("wallet") || body.contains("congratulation")
                || body.contains("profit") || body.contains("term") || body.contains("plan") || body.contains("secure")
                || body.contains("sodexo") || body.contains("netmeds") || body.contains("low") || body.contains("free")
                || body.contains("congratulations") || body.contains("insurance") || body.contains("presidential")
                || body.contains("awaited") || body.contains("celebration") || body.contains("industries")
                || body.contains("coding") || body.contains("billion") || body.contains("credit") || body.contains("x-mas")
                || body.contains("1mgcash") || body.contains("class") || body.contains("smartwatch") || body.contains("future")
                || body.contains("factory") || body.contains("styles") || body.contains("fresh") || body.contains("sip")
                || body.contains("lenskart") || body.contains("luck") || body.contains("medicals") || body.contains("gift")
                || body.contains("floor") || body.contains("schemes") || body.contains("servicing") || body.contains("neucoins")
                || body.contains("missed") || body.contains("anytime") || body.contains("subscription"));
    }
}