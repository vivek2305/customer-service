package com.aern.customerservice.service.expense;

import com.aern.customerservice.entity.ExpenseTransactionEntity;
import com.aern.customerservice.model.expenses.ExpenseRequest;
import com.aern.customerservice.model.expenses.MessageTransaction;
import com.aern.customerservice.model.expenses.Messages;
import com.aern.customerservice.model.expenses.MessageTransactions;
import com.aern.customerservice.model.expenses.SingleExpenseRequest;
import com.aern.customerservice.repository.ExpensesRepository;
import com.aern.customerservice.repository.GraphRepository;
import com.aern.customerservice.service.expense.extractors.AmountExtractor;
import com.aern.customerservice.service.expense.extractors.DateExtractor;
import com.aern.customerservice.service.expense.extractors.MerchantExtractor;
import com.aern.customerservice.service.expense.extractors.PaymentModeExtractor;
import com.aern.customerservice.service.expense.extractors.TransactionModeExtractor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExpenseApiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExpenseApiService.class);

    private final ExpensesRepository expensesRepository;
    private final MerchantService merchantService;
    private final GraphRepository graphRepository;
    private final TransactionalMessageFilters transactionalMessageFilters;

    @Value("${message.transaction.version.enabled}")
    private Boolean isFlagEnabled;

    public ExpenseApiService(ExpensesRepository expensesRepository, MerchantService merchantService,
                             GraphRepository graphRepository, TransactionalMessageFilters transactionalMessageFilters) {
        this.expensesRepository = expensesRepository;
        this.merchantService = merchantService;
        this.graphRepository = graphRepository;
        this.transactionalMessageFilters = transactionalMessageFilters;
    }

    public void extractMessageDetails(ExpenseRequest expenseRequest) {
        if (isFlagEnabled) {
            transactionalMessageFilters.filterMesssages(expenseRequest);
            return;
        }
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
                expenseTransaction.setCategory(merchantService.getCategory(merchant));
                expenseTransaction.setSms(m.getBody());
                expenseTransaction.generateExpenseId();
                if (expenseTransaction.getMerchant().equals("OTHERS") &&
                        !expenseTransaction.getPaymentMode().equals("others")) {
                    String merchants = capitalizeFirstCharacter(expenseTransaction.getPaymentMode()).toUpperCase()+"-"+"TRANSACTION";
                    expenseTransaction.setMerchant(merchants.toUpperCase());
                    expenseTransaction.setCategory("TRANSFERS");
                }else if (expenseTransaction.getMerchant().equals("OTHERS")){
                    expenseTransaction.setMerchant
                            (capitalizeFirstCharacter(expenseTransaction.getTransactionType()).toUpperCase()+"-"+"TRANSACTION");
                    expenseTransaction.setCategory("TRANSFERS");
                }
                String category = expenseTransaction.getCategory().toLowerCase();
                expenseTransaction.setIconLink("https://aern-terms-and-conditions.s3.ap-south-1.amazonaws.com/categories/"+category.toLowerCase()+".svg");
                entityList.add(expenseTransaction);
            } catch (Exception ex) {
                log.error("exception caught processing transaction :{}" + ex.getLocalizedMessage());
            }
        }
        log.info("saving {} transactions out of {} transactions", entityList.size(), tT.size());
        expensesRepository.saveAll(entityList);
        log.info("request processing is completed");
    }

    private String getTransactionTime(Long date) {
        LocalTime localTime = Instant.ofEpochMilli(date).atZone(ZoneId.systemDefault()).toLocalTime();
        return localTime.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public MessageTransactions getTransactions(String phoneNumber, String referenceNo, String fromDate,
                                               String toDate, String category, String transactionMode,
                                               String pageNo, String pageCount, Boolean info) {

        if (Objects.nonNull(referenceNo) && Objects.isNull(fromDate) && Objects.isNull(toDate) &&
                Objects.isNull(category) && Objects.isNull(pageNo) && Objects.isNull(pageCount)) {
            return getTransactionsByReferenceNo(phoneNumber, referenceNo);
        }
        if (Objects.isNull(referenceNo) && Objects.nonNull(fromDate) && Objects.nonNull(toDate) &&
                Objects.isNull(category) && Objects.nonNull(pageNo) && Objects.nonNull(pageCount)) {
            return getTransactionsByTransactionDates(phoneNumber, fromDate, toDate, pageNo, pageCount, transactionMode);
        }
        if (Objects.isNull(referenceNo) && Objects.isNull(fromDate) && Objects.isNull(toDate) &&
                Objects.nonNull(category) && Objects.nonNull(pageNo) && Objects.nonNull(pageCount)) {
            return getTransactionsByCategory(phoneNumber, category, pageNo, pageCount);
        }
        if (Objects.nonNull(info) && info) {
            return getCreditDebitAmountInfo(phoneNumber);
        }
        return getTransactionByTransactionMode(phoneNumber, transactionMode, pageNo, pageCount);
    }

    private MessageTransactions getCreditDebitAmountInfo(String phoneNumber) {
        Double debitAmount = graphRepository.queryByTransType("DEBIT", phoneNumber);
        Double creditAmount = graphRepository.queryByTransType("CREDIT", phoneNumber);
        return MessageTransactions.builder()
                .creditAmount(creditAmount == null ? 0.0 : creditAmount)
                .debitAmount(debitAmount == null ? 0.0 : debitAmount).build();
    }

    private MessageTransactions getTransactionsByReferenceNo(String phoneNumber, String referenceNo) {
        LOGGER.info("fetching transaction by referenceNo :{}", referenceNo);
        ExpenseTransactionEntity expenseTransaction =
                expensesRepository.findByPhoneNumberAndExpenseRefNo(phoneNumber, referenceNo);
        MessageTransaction transaction = new MessageTransaction();
        BeanUtils.copyProperties(expenseTransaction, transaction);
        return MessageTransactions.builder().transaction(transaction).build();
    }

    private MessageTransactions getTransactionsByTransactionDates(String phoneNumber, String fromDate, String toDate,
                                                                  String pageNo, String pageCount, String transactionMode) {
        LOGGER.info("fetching transactions by fromDate :{} , toDate :{}", fromDate, toDate);
        LocalDate fromLocalDate = LocalDate.parse(fromDate);
        LocalDate toLocalDate = LocalDate.parse(toDate);
        Pageable pageable = PageRequest.of(Integer.parseInt(pageNo), Integer.parseInt(pageCount),
                Sort.by("transactionDate").descending());
        List<MessageTransaction> messageTransactions = new ArrayList<>();
        Page<ExpenseTransactionEntity> transactionEntityPage;
        if (Objects.equals(fromLocalDate, toLocalDate)) {
            transactionEntityPage = expensesRepository.findByPhoneNumberAndTransactionDate(phoneNumber, fromLocalDate,
                    pageable);
            transactionEntityPage.getContent()
                    .stream().filter(t ->t.getAmount() > 0)
                    .forEach(t -> {
                        MessageTransaction transaction = new MessageTransaction();
                        BeanUtils.copyProperties(t, transaction);
                        messageTransactions.add(transaction);
                    });
            return MessageTransactions.builder().transactionList(messageTransactions)
                    .totalElements(transactionEntityPage.getTotalElements()).build();
        } else {
            transactionEntityPage = expensesRepository.findByPhoneNumberAndTransactionDateBetween(phoneNumber,
                    fromLocalDate,toLocalDate,pageable);
            if (StringUtils.hasText(transactionMode)) {
                transactionEntityPage.getContent()
                        .stream().filter(t ->t.getAmount() > 0)
                        .forEach(t -> {
                            MessageTransaction transaction = new MessageTransaction();
                            BeanUtils.copyProperties(t, transaction);
                            messageTransactions.add(transaction);
                        });
                List<MessageTransaction> messageTransactionList = messageTransactions.stream()
                        .filter(mt -> mt.getTransactionType().equals(transactionMode)).collect(Collectors.toList());
                return MessageTransactions.builder()
                        .transactionList(messageTransactionList)
                        .totalElements(Long.valueOf(messageTransactionList.size())).build();
            } else {
                transactionEntityPage.getContent()
                        .stream().filter(t ->t.getAmount() > 0)
                        .forEach(t -> {
                            MessageTransaction transaction = new MessageTransaction();
                            BeanUtils.copyProperties(t, transaction);
                            messageTransactions.add(transaction);
                        });
                return MessageTransactions.builder()
                        .transactionList(messageTransactions)
                        .totalElements(transactionEntityPage.getTotalElements()).build();
            }
        }
    }

    private MessageTransactions getTransactionsByCategory(String phoneNumber, String category,
                                                          String pageNo, String pageCount) {
        LOGGER.info("fetching transaction by category :{}", category);
        Pageable pageable = PageRequest.of(Integer.parseInt(pageNo), Integer.parseInt(pageCount),
                Sort.by("transactionDate").descending());
        Page<ExpenseTransactionEntity> transactionEntityPage =
                expensesRepository.findByPhoneNumberAndCategory(phoneNumber, category, pageable);
        List<MessageTransaction> messageTransactions = new ArrayList<>();
        transactionEntityPage.getContent()
                .forEach(t -> {
                    MessageTransaction transaction = new MessageTransaction();
                    BeanUtils.copyProperties(t, transaction);
                    messageTransactions.add(transaction);
                });
        return MessageTransactions.builder().totalElements(transactionEntityPage.getTotalElements())
                .transactionList(messageTransactions).build();
    }

    private MessageTransactions getTransactionByTransactionMode(String phoneNumber, String transactionMode,
                                                                String pageNo, String pageCount) {
        LOGGER.info("fetching transaction by transactionMode :{}", transactionMode);
        Pageable pageable = PageRequest.of(Integer.parseInt(pageNo), Integer.parseInt(pageCount),
                Sort.by("transactionDate").descending());
        Page<ExpenseTransactionEntity> transactionEntityPage =
                expensesRepository.findByPhoneNumberAndTransactionType(phoneNumber, transactionMode, pageable);
        List<MessageTransaction> messageTransactions = new ArrayList<>();
        transactionEntityPage.getContent()
                .forEach(t -> {
                    MessageTransaction transaction = new MessageTransaction();
                    BeanUtils.copyProperties(t, transaction);
                    messageTransactions.add(transaction);
                });
        return MessageTransactions.builder().transactionList(messageTransactions).build();
    }

    public MessageTransactions getLastTransactions(String phoneNumber, String transactionMode, String value) {
        Pageable pageable = PageRequest.of(0, Integer.parseInt(value),
                Sort.by("transactionDate").descending());
        Page<ExpenseTransactionEntity> transactionEntityPage =
                expensesRepository.findByPhoneNumberAndTransactionType(phoneNumber, transactionMode, pageable);
        List<MessageTransaction> messageTransactions = new ArrayList<>();
        transactionEntityPage.getContent()
                .forEach(t -> {
                    MessageTransaction transaction = new MessageTransaction();
                    BeanUtils.copyProperties(t, transaction);
                    messageTransactions.add(transaction);
                });
        return MessageTransactions.builder().transactionList(messageTransactions).build();
    }

    public MessageTransactions postSingleTransaction(SingleExpenseRequest expenseRequest) {
        List<Messages> tT = new ArrayList<>();
        tT.add(Messages.builder()
                .date(expenseRequest.getTransaction().getDate())
                .address(expenseRequest.getTransaction().getAddress())
                .body(expenseRequest.getTransaction().getBody().toLowerCase()).build());
        tT = tT.stream()
                .filter(t -> t.isPromotionalMessage()).collect(Collectors.toList());
        List<ExpenseTransactionEntity> entityList = new ArrayList<>();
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
                expenseTransaction.setCategory(merchantService.getCategory(merchant));
                expenseTransaction.setSms(m.getBody());
                expenseTransaction.generateExpenseId();
                if (expenseTransaction.getMerchant().equals("OTHERS") &&
                        !expenseTransaction.getPaymentMode().equals("others")) {
                    String merchants = capitalizeFirstCharacter(expenseTransaction.getPaymentMode()).toUpperCase()+"-"+"TRANSACTION";
                    expenseTransaction.setMerchant(merchants);
                    expenseTransaction.setCategory("TRANSFERS");
                }else if (expenseTransaction.getMerchant().equals("OTHERS")){
                    expenseTransaction.setMerchant(
                            capitalizeFirstCharacter(expenseTransaction.getTransactionType()).toUpperCase()+"-"+"TRANSACTION");
                    expenseTransaction.setCategory("TRANSFERS");
                }
                String category = expenseTransaction.getCategory().toLowerCase();
                expenseTransaction
                        .setIconLink("https://aern-terms-and-conditions.s3.ap-south-1.amazonaws.com/categories/"+category+".svg");
                entityList.add(expenseTransaction);
            } catch (Exception ex) {
                log.error("exception caught processing transaction :{}" + ex.getLocalizedMessage());
            }
        }
        log.info("saving single transactions", entityList.size(), tT.size());
        expensesRepository.saveAll(entityList);
        log.info("request processing is completed");
        MessageTransaction transaction = new MessageTransaction();
        if (Objects.nonNull(entityList)) {
            BeanUtils.copyProperties(entityList.get(0),transaction);
            return MessageTransactions.builder().transaction(transaction).build();
        }
        return MessageTransactions.builder().transaction(transaction).build();
    }

    private String capitalizeFirstCharacter(String paymentMode) {
        String result= paymentMode;
        result = result.substring(0,1).toUpperCase() + result.substring(1).toLowerCase();
        return result;
    }
}
