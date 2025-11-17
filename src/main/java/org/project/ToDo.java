package org.project;

public class ToDo {
    private int id;
    private String name;
    private String description;
    private boolean done;

    public ToDo(int id, String name, String description, boolean done) {
        this.description = description;
        this.id = id;
        this.name = name;
        this.done = done;
    }

    public ToDo(String name, String description, boolean done) {
        this(-1, name, description, done);
    }

    public void setName (String name) {
        this.name = name;
    }

    public void setDescription (String description) {
        this.description = description;
    }

    public void setDone() {
        this.done = true;
    }

    public void setUndone() {
        this.done = false;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public Boolean getDone() {
        return this.done;
    }
}
