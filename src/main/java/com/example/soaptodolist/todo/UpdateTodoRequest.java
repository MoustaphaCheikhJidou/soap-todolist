package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UpdateTodoRequest", propOrder = { "id", "title", "description", "completed" })
@XmlRootElement(name = "updateTodoRequest", namespace = "http://example.com/soaptodolist/todo")
public class UpdateTodoRequest {

    @XmlElement(required = true)
    private long id;

    @XmlElement(required = true)
    private String title;

    @XmlElement
    private String description;

    @XmlElement(required = true)
    private boolean completed;

    public long getId() {
        return id;
    }

    public void setId(long value) {
        this.id = value;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String value) {
        this.title = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String value) {
        this.description = value;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean value) {
        this.completed = value;
    }
}
