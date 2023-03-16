package com.aern.customerservice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "EXP_TXN" , schema = "transdb")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExpenseTransactionEntity extends BaseAuditEntity implements Serializable {

    @Id
    @Column(name = "EXPENSE_ID" , unique = true)
    private String expenseId;
    @Column(name = "REFERENCE_NO")
    private String expenseRefNo;
    @Column(name = "PHONE_NUMBER")
    private String phoneNumber;
    @Column(name = "AMOUNT" , columnDefinition = "DECIMAL(10,2)")
    private Double amount;
    @Column(name = "PAY_MODE")
    private String paymentMode;
    @Column(name = "TRANS_TYPE")
    private String transactionType;
    @Column(name = "T_DATE")
    private LocalDate transactionDate;
    @Column(name = "VENDOR")
    private String merchant;
    @Column(name = "CATEGORY")
    private String category;
    @Column(name = "T_TIME")
    private String transactionTime;
    @Column(name = "SMS_BODY" , length = 4000)
    private String sms;
    @Column(name = "icon_link" , length = 4000)
    private String iconLink;

    public void generateExpenseId() {
        String idString = String.valueOf(amount) + paymentMode + transactionType + sms;
        int hashCode = idString.hashCode();
        expenseId = Long.toString(Math.abs((long) hashCode));
    }
}
