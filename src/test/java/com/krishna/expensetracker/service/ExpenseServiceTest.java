package com.krishna.expensetracker.service;

import com.krishna.expensetracker.entity.Expense;
import com.krishna.expensetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseServiceTest {
    private final ExpenseRepository repository = mock(ExpenseRepository.class);
    private final ExpenseService service = new ExpenseService(repository);

    @Test
    void emptyHistoryHasZeroSpending() {
        when(repository.findAllByOrderByDateDesc()).thenReturn(List.of());
        assertEquals(0, BigDecimal.ZERO.compareTo(service.getTotalSpending()));
    }

    @Test
    void addsDecimalAmountsWithoutFloatingPointRounding() {
        when(repository.findAllByOrderByDateDesc()).thenReturn(List.of(
                Expense.builder().amount(new BigDecimal("0.10")).build(),
                Expense.builder().amount(new BigDecimal("0.20")).build()));
        assertEquals(new BigDecimal("0.30"), service.getTotalSpending());
    }

    @Test
    void returnsRepositoryOrderedResults() {
        List<Expense> ordered = List.of(
                Expense.builder().amount(BigDecimal.TEN).build(),
                Expense.builder().amount(BigDecimal.ONE).build());
        when(repository.findAllByOrderByDateDesc()).thenReturn(ordered);
        assertEquals(ordered, service.getAllExpenses());
        verify(repository).findAllByOrderByDateDesc();
    }
}
