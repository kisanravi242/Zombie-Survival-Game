
package org.zombie.structures;

public class CustomStack<T> {

    private Object[] items = new Object[10];
    private int top = -1;

    // Insert an element
    public void push(T value) {

        if (top == items.length - 1) {

            Object[] bigger = new Object[items.length * 2];

            for (int i = 0; i < items.length; i++) {
                bigger[i] = items[i];
            }

            items = bigger;
        }

        items[++top] = value;
    }

    // Remove and return the top element
    @SuppressWarnings("unchecked")
    public T pop() {

        if (isEmpty()) {
            return null;
        }

        T value = (T) items[top];

        items[top--] = null;

        return value;
    }

    // View the top element
    @SuppressWarnings("unchecked")
    public T peek() {

        if (isEmpty()) {
            return null;
        }

        return (T) items[top];
    }

    // Check whether stack is empty
    public boolean isEmpty() {
        return top == -1;
    }

    // Return number of elements
    public int size() {
        return top + 1;
    }

    // Return current array capacity
    public int capacity() {
        return items.length;
    }

    // Remove all elements
    public void clear() {

        for (int i = 0; i <= top; i++) {
            items[i] = null;
        }

        top = -1;
    }
}
