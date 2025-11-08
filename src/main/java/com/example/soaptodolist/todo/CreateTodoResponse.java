package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CreateTodoResponse", propOrder = { "todo" })
@XmlRootElement(name = "createTodoResponse", namespace = "http://example.com/soaptodolist/todo")
public class CreateTodoResponse {

    @XmlElement(required = true)
    private Todo todo;

    public Todo getTodo() {
        return todo;
    }

    public void setTodo(Todo value) {
        this.todo = value;
    }
}
