package com.krishna.expensetracker.repository;

import com.krishna.expensetracker.entity.Expense;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ExpenseRepositoryTest {
    @Autowired
    private ExpenseRepository repository;

    @Test
    void aggregatesExactAmountsAndSortsByTotalDescending() {
        repository.saveAllAndFlush(List.of(
                expense("Lunch", "Food", "2.50", 1),
                expense("Dinner", "Food", "3.25", 2),
                expense("Train", "Transport", "4.00", 3)));

        List<CategoryTotal> totals = repository.sumAmountsByCategory();

        assertEquals(2, totals.size());
        assertEquals("Food", totals.get(0).getCategory());
        assertEquals(0, new BigDecimal("5.75").compareTo(totals.get(0).getTotal()));
        assertEquals("Transport", totals.get(1).getCategory());
        assertEquals(0, new BigDecimal("4.00").compareTo(totals.get(1).getTotal()));
    }

    @Test
    void emptyDatabaseHasNoCategoryTotals() {
        assertTrue(repository.sumAmountsByCategory().isEmpty());
    }

    private Expense expense(String description, String category, String amount, int day) {
        return Expense.builder().description(description).category(category)
                .amount(new BigDecimal(amount)).date(LocalDate.of(2026, 1, day)).build();
    }
}
