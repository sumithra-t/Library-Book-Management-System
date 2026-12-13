package com.codegnan.app.model;

/**
 * Represents a registered library member who can borrow books.
 */
public class Member extends User {
    private final String department;

    public Member(int id, String name, String department) {
        super(id, name);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public void showProfile() {
        System.out.println("Member ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Department: " + department);
    }
}
