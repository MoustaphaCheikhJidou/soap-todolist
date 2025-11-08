package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CreateTodoRequest", propOrder = { "title", "description" })
@XmlRootElement(name = "createTodoRequest", namespace = "http://example.com/soaptodolist/todo")
public class CreateTodoRequest {

    @XmlElement(required = true)
    private String title;

    @XmlElement
    private String description;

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
}
