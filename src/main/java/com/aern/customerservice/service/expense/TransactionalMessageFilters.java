package com.aern.customerservice.service.expense;

import com.aern.customerservice.model.expenses.ExpenseRequest;
import org.springframework.stereotype.Component;

@Component
public class TransactionalMessageFilters {
    public void filterMesssages(ExpenseRequest expenseRequest) {
    }
}
