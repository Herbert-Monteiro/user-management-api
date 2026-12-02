package com.herbertmonteiro.usermanagementapi.repository;

import com.herbertmonteiro.usermanagementapi.entity.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class BookOptimisticLockTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Atualização com versão antiga do livro é rejeitada")
    void shouldRejectStaleUpdate() {
        Book saved = bookRepository.save(Book.builder()
                .title("Lock Test")
                .author("Autor")
                .isbn("LOCK-TEST-0001")
                .quantity(1)
                .build());

        Book first = bookRepository.findById(saved.getId()).orElseThrow();
        Book second = bookRepository.findById(saved.getId()).orElseThrow();

        first.setQuantity(0);
        bookRepository.save(first);

        second.setQuantity(0);
        assertThatThrownBy(() -> bookRepository.save(second))
                .isInstanceOf(OptimisticLockingFailureException.class);

        bookRepository.deleteById(saved.getId());
    }
}
