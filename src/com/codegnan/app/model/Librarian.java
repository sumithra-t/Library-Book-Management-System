package com.codegnan.app.model;

/**
 * Built-in Librarian role with administrative access to catalog and loans.
 */
public class Librarian extends User {
    public Librarian() {
        super(0, "Librarian");
    }

    @Override
    public void showProfile() {
        System.out.println("Library ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Role: Librarian");
    }
}
