package com.aern.customerservice.repository;

import com.aern.customerservice.entity.ExpenseTransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ExpensesRepository extends JpaRepository<ExpenseTransactionEntity , String> {
    Page<ExpenseTransactionEntity> findByPhoneNumberAndTransactionDateBetween(String phoneNumber , LocalDate fromDate ,
                                                                              LocalDate toDate , Pageable pageable);
    List<ExpenseTransactionEntity> findByPhoneNumberAndTransactionDateBetween(String phoneNumber , LocalDate fromDate ,
                                                                       LocalDate toDate);
    ExpenseTransactionEntity findByPhoneNumberAndExpenseRefNo(String phoneNumber , String referenceNo);
    Page<ExpenseTransactionEntity> findByPhoneNumberAndCategory(String phoneNumber , String category ,
                                                                           Pageable pageable);

    Page<ExpenseTransactionEntity> findByPhoneNumberAndTransactionDate(String phoneNumber, LocalDate fromLocalDate,
                                                                       Pageable pageable);

    Page<ExpenseTransactionEntity> findByPhoneNumberAndTransactionType(String phoneNumber, String transactionMode,
                                                                       Pageable pageable);

    Page<ExpenseTransactionEntity> findByPhoneNumberAndTransactionTypeAndTransactionDateBetween(String phoneNumber,
                                                                                                String transactionMode,
                                                                                                LocalDate fromLocalDate,
                                                                                                LocalDate toLocalDate,
                                                                                                Pageable pageable);
}
