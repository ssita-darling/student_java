package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class BookTest {

    @Test
    void bookWithSameIsbnFindsValueInHashMap() {
        Map<Book, Integer> stock = new HashMap<>();
        stock.put(new Book("978-5-17-1", "Java"), 3);

        Integer result = stock.get(new Book("978-5-17-1", "Другое название"));

        assertEquals(3, result);
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book first = new Book("111", "Java");
        Book second = new Book("222", "Java");

        assertNotEquals(first, second);
    }
}
