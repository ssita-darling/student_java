package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Учебная реализация стека по принципу LIFO. */
public final class Stack<T> {
    private final List<T> elements = new ArrayList<>();

    public void push(T value) {
        elements.add(Objects.requireNonNull(value, "value must not be null"));
    }

    public T pop() {
        ensureNotEmpty();
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        ensureNotEmpty();
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    private void ensureNotEmpty() {
        if (elements.isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
    }
}