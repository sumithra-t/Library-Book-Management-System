package com.codegnan.app.model;

/**
 * Base representation of a library system user (Librarian or Member).
 */
public abstract class User {
    private final int id;
    private final String name;

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract void showProfile();
}
