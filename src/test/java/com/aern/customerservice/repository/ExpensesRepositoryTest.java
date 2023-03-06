package com.aern.customerservice.repository;

import com.aern.customerservice.entity.ExpenseTransactionEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class ExpensesRepositoryTest {

    private static final LocalDate FROM_DATE = LocalDate.parse("2022-05-23");
    private static final LocalDate TO_DATE = LocalDate.parse("2022-12-10");
    private static final String PHONE_NUMBER = "8500000780";
    private static final Pageable PAGEABLE = PageRequest.of(0, 1);
    private static final String REFERENCE_1 = "50ebd445-31e4-422e-ba3d-fa35c6dd8462";
    private static final String REFERENCE_2 = "5ef303ee-606e-467b-9881-0945cd1904cd";

    @Mock
    private ExpensesRepository expensesRepository;

    @Test
    @DisplayName("Testing Dependency availability")
    void injectedComponentsAreNotNull() {
        assertThat(expensesRepository).isNotNull();
    }

    @Test
    @DisplayName("Find By PhoneNumber And TransactionDate Between using pagination")
    void findByPhoneNumberAndTransactionDateBetweenTest() {
        when(expensesRepository
                .findByPhoneNumberAndTransactionDateBetween(PHONE_NUMBER, FROM_DATE, TO_DATE, PAGEABLE))
                .thenReturn(Page.empty());
        Page<ExpenseTransactionEntity> response =
                expensesRepository.findByPhoneNumberAndTransactionDateBetween(PHONE_NUMBER, FROM_DATE, TO_DATE, PAGEABLE);
        assertNotNull(response);
        assertEquals(0, response.getTotalElements());
        assertEquals(0, response.getContent().size());
    }

    @Test
    @DisplayName("Find By PhoneNumber And TransactionDate Between")
    void findByPhoneNumberAndTransactionDateTest() {
        when(expensesRepository.findByPhoneNumberAndTransactionDateBetween(PHONE_NUMBER, FROM_DATE, TO_DATE))
                .thenReturn(listResponse());
        List<ExpenseTransactionEntity> response =
                expensesRepository.findByPhoneNumberAndTransactionDateBetween(PHONE_NUMBER, FROM_DATE, TO_DATE);
        assertNotNull(response);
        assertEquals(2, response.size());
        /* Checking Transaction Mode */
        assertEquals("DEBIT", response.get(0).getTransactionType());
        assertEquals("CREDIT", response.get(1).getTransactionType());
        /* Checking Categories */
        assertEquals("ENTERTAINMENT", response.get(0).getCategory());
        assertEquals("UTILITIES", response.get(1).getCategory());
        /* Checking Merchant */
        assertEquals("BOOKMYSHOW", response.get(0).getMerchant());
        assertEquals("CREDITCARD", response.get(1).getMerchant());
        /* Checking PaymentMode */
        assertEquals("UPI", response.get(0).getPaymentMode());
        assertEquals("OTHERS", response.get(1).getPaymentMode());
    }

    @Test
    @DisplayName("Find By phoneNumber and Expense Reference No")
    void findByPhoneNumberAndExpenseRefNoTest() {
        when(expensesRepository.findByPhoneNumberAndExpenseRefNo(PHONE_NUMBER, REFERENCE_1))
                .thenReturn(listResponse().get(0));
        ExpenseTransactionEntity response =
                expensesRepository.findByPhoneNumberAndExpenseRefNo(PHONE_NUMBER, REFERENCE_1);
        assertNotNull(response);
        assertEquals("BOOKMYSHOW", response.getMerchant());
        assertEquals("UPI", response.getPaymentMode());
        assertEquals("ENTERTAINMENT", response.getCategory());
        assertEquals("DEBIT", response.getTransactionType());
    }

    @Test
    void findByPhoneNumberAndTransactionCategory() {
        when(expensesRepository
                .findByPhoneNumberAndCategory(PHONE_NUMBER, "UTILITIES", PAGEABLE))
                .thenReturn(Page.empty());
        Page<ExpenseTransactionEntity> response =
                expensesRepository.findByPhoneNumberAndCategory(PHONE_NUMBER, "UTILITIES", PAGEABLE);
        assertNotNull(response);
        assertEquals(0, response.getTotalElements());
        assertEquals(0, response.getContent().size());
    }

    List<ExpenseTransactionEntity> listResponse() {
        List<ExpenseTransactionEntity> entityList = new ArrayList<>();
        entityList.add(ExpenseTransactionEntity.builder().expenseRefNo(REFERENCE_1).category("ENTERTAINMENT")
                .merchant("BOOKMYSHOW").transactionType("DEBIT").transactionDate(LocalDate.parse("2022-12-22"))
                .paymentMode("UPI").build());
        entityList.add(ExpenseTransactionEntity.builder().expenseRefNo(REFERENCE_2).category("UTILITIES")
                .merchant("CREDITCARD").transactionType("CREDIT").transactionDate(LocalDate.parse("2022-12-22"))
                .paymentMode("OTHERS").build());
        return entityList;
    }

}