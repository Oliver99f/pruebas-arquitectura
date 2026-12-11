package ec.edu.arq.transactions;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

abstract class TransactionRepositoryChecks {
    @Autowired TransactionRepository repository;
    @Autowired EntityManager entityManager;

    @Test
    void returnsOnlyTransactionsWithinInclusiveRangeInDateOrder() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = from.plusDays(4);
        repository.saveAll(List.of(
                new Transaction(to, new BigDecimal("30.00")),
                new Transaction(to.plusDays(1), new BigDecimal("99.00")),
                new Transaction(from, new BigDecimal("10.00")),
                new Transaction(from.minusDays(1), new BigDecimal("99.00")),
                new Transaction(from.plusDays(2), new BigDecimal("20.00"))));
        repository.flush();
        entityManager.clear();

        var results = repository.findByOccurredOnBetweenOrderByOccurredOnAscIdAsc(from, to);

        assertThat(results).extracting(Transaction::getOccurredOn)
                .containsExactly(from, from.plusDays(2), to);
        assertThat(results).extracting(Transaction::getAmount)
                .containsExactly(new BigDecimal("10.00"), new BigDecimal("20.00"), new BigDecimal("30.00"));
    }

    @Test
    void returnsEmptyListWhenThereAreNoMatchingTransactions() {
        LocalDate day = LocalDate.of(2026, 12, 2);
        repository.saveAndFlush(new Transaction(day.minusDays(1), new BigDecimal("15.00")));
        entityManager.clear();

        assertThat(repository.findByOccurredOnBetweenOrderByOccurredOnAscIdAsc(day, day)).isEmpty();
    }
}
