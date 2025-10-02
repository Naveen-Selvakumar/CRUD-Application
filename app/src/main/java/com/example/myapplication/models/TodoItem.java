package com.example.myapplication.models;


public class TodoItem {
    private String id;
    private String task;
    private boolean isCompleted;

    public TodoItem() {
        // Default constructor required for calls to DataSnapshot.getValue(TodoItem.class)
    }

    public TodoItem(String id, String task, boolean isCompleted) {
        this.id = id;
        this.task = task;
        this.isCompleted = isCompleted;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}