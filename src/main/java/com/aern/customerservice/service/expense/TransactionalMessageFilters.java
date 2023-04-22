package com.aern.customerservice.service.expense;

import com.aern.customerservice.entity.ExpenseTransactionEntity;
import com.aern.customerservice.model.expenses.ExpenseRequest;
import com.aern.customerservice.model.expenses.Messages;
import com.aern.customerservice.repository.ExpensesRepository;
import com.aern.customerservice.service.expense.extractors.AmountExtractor;
import com.aern.customerservice.service.expense.extractors.CategoryExtractor;
import com.aern.customerservice.service.expense.extractors.DateExtractor;
import com.aern.customerservice.service.expense.extractors.MerchantExtractor;
import com.aern.customerservice.service.expense.extractors.PaymentModeExtractor;
import com.aern.customerservice.service.expense.extractors.TransactionModeExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TransactionalMessageFilters {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionalMessageFilters.class);

    private static final String S3_URL ="https://aern-terms-and-conditions.s3.ap-south-1.amazonaws.com/categories/";

    private final ExpensesRepository expensesRepository;
    private final MerchantService merchantService;

    public TransactionalMessageFilters(ExpensesRepository expensesRepository, MerchantService merchantService) {
        this.expensesRepository = expensesRepository;
        this.merchantService = merchantService;
    }


    public void filterMesssages(ExpenseRequest expenseRequest) {

        List<ExpenseTransactionEntity> entityList = new ArrayList<>();
        LOGGER.info("BEFORE applying filters totalCount :{}", expenseRequest.getTransactions().size());
        List<Messages> tT = expenseRequest.getTransactions().stream()
                .map(messages -> Messages.builder()
                        .body(messages.getBody().toLowerCase())
                        .date(messages.getDate())
                        .address(messages.getAddress()).build()).collect(Collectors.toList());
        tT = tT.stream()
                .filter(t -> !t.isPromotionalMessage()).collect(Collectors.toList());

        LOGGER.info("AFTER applying filters totalCount:{}", tT.size());
        for (Messages m : tT) {
            try {
                String merchant = MerchantExtractor.findMerchant(m.getBody());
                ExpenseTransactionEntity expenseTransaction = new ExpenseTransactionEntity();
                expenseTransaction.setExpenseRefNo(UUID.randomUUID().toString());
                expenseTransaction.setPhoneNumber(expenseRequest.getPhoneNumber());
                expenseTransaction.setPaymentMode(PaymentModeExtractor.payMode(m.getBody()));
                expenseTransaction.setMerchant(merchantService.getMerchant(merchant));
                expenseTransaction.setAmount(AmountExtractor.amount(m.body));
                expenseTransaction.setTransactionTime(getTransactionTime(m.getDate()));
                expenseTransaction.setTransactionType(TransactionModeExtractor.transactionMode(m.getBody()));
                expenseTransaction.setTransactionDate(DateExtractor.localDate(m.getDate()));
                expenseTransaction.setCategory(CategoryExtractor.findCategory(m.getBody()));
                if (expenseTransaction.getCategory().contains("card")) {
                    expenseTransaction.setCategory("CARD");
                }
                if ((expenseTransaction.getMerchant().equals("UPI") || expenseTransaction.getMerchant().equals("CARD")) &&
                        (expenseTransaction.getTransactionType().equals("DEBIT") ||
                                expenseTransaction.getTransactionType().contains("CREDIT"))) {
                    expenseTransaction.setMerchant(expenseTransaction.getMerchant()+" "+ "TRANSFERS");
                }
                if (expenseTransaction.getMerchant().equals("unknown") &&
                        !expenseTransaction.getPaymentMode().equals("others")
                        && (expenseTransaction.getTransactionType().equals("DEBIT")
                        || expenseTransaction.getTransactionType().equals("CREDIT"))) {
                    expenseTransaction.setMerchant(expenseTransaction.getPaymentMode().toUpperCase()+" "+"TRANSACTION");
                }
                expenseTransaction.setSms(m.getBody());
                expenseTransaction.generateExpenseId();
                String category = expenseTransaction.getCategory().toLowerCase();
                expenseTransaction.setIconLink(S3_URL+category.toLowerCase()+".svg");
                if (expenseTransaction.getAmount() > 0) {
                    entityList.add(expenseTransaction);
                }
            } catch (Exception ex) {
                LOGGER.error("exception caught processing transaction :{}" + ex.getLocalizedMessage());
            }
        }
        LOGGER.info("saving {} transactions out of {} transactions", entityList.size(), tT.size());
        expensesRepository.saveAll(entityList);
        LOGGER.info("request processing is completed");
    }

    private String getTransactionTime(Long date) {
        LocalTime localTime = Instant.ofEpochMilli(date).atZone(ZoneId.systemDefault()).toLocalTime();
        return localTime.format(DateTimeFormatter.ofPattern("HH:mm"));
    }
}
