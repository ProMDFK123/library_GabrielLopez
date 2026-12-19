/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library;

import cl.ucn.disc.arqsist.library.dao.BookDao;
import cl.ucn.disc.arqsist.library.db.Database;
import cl.ucn.disc.arqsist.library.model.Book;
import cl.ucn.disc.arqsist.library.model.Page;
import cl.ucn.disc.arqsist.library.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class BookPaginationTest {

    private BookService service;

    @BeforeEach
    void setUp() throws Exception {
        Database db = new Database("jdbc:sqlite::memory:");
        BookDao bookDao = new BookDao(db.connectionSource());
        service = new BookService(bookDao);
        for (int i = 1; i <= 25; i++) {
            service.create(new Book("Book " + i, "Author " + i, String
                    .format("%013d", i), 3));
        }
    }

    @Test
    void defaultPageHasTwentyItems() {
        Page<Book> page = service.listPage(1, 20);
        assertEquals(20, page.items().size());
        assertEquals(1, page.page());
        assertEquals(20, page.size());
        assertEquals(25, page.total());
        assertEquals(1, page.items().get(0).getId());
    }

    @Test
    void secondPageOrdersById() {
        Page<Book> page = service.listPage(2, 10);
        assertEquals(10, page.items().size());
        assertEquals(11, page.items().get(0).getId());
        assertEquals(25, page.total());
    }

    @Test
    void pagePastEndIsEmpty() {
        Page<Book> page = service.listPage(100, 10);
        assertTrue(page.items().isEmpty());
        assertEquals(25, page.total());
    }

    @Test
    void rejectsInvalidPageAndSize() {
        assertThrows(IllegalArgumentException.class, () -> service.listPage(0, 20));
        assertThrows(IllegalArgumentException.class, () -> service.listPage(1, 0));
        assertThrows(IllegalArgumentException.class, () -> service.listPage(1, 101));
    }
}
