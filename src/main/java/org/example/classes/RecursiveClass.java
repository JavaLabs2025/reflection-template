package org.example.classes;

public class RecursiveClass {
    private RecursiveClass next;

    public RecursiveClass(RecursiveClass next) { this.next = next; }
    public RecursiveClass getNext() { return next; }
}
