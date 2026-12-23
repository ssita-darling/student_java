package edu.course.lab06;

/** Простая обобщенная коробка, хранящая одно значение заданного типа. */
public final class Box<T> {
    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }
}