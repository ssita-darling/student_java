package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {

    @Test
    void storesAndUpdatesString() {
        Box<String> box = new Box<>("hello");

        assertEquals("hello", box.get());
        box.set("world");
        assertEquals("world", box.get());
    }

    @Test
    void storesInteger() {
        Box<Integer> box = new Box<>(42);

        assertEquals(42, box.get());
    }

    // Не компилируется: Box<String> text = new Box<>(123);
    // Параметр типа не позволяет положить Integer в Box<String>.
}