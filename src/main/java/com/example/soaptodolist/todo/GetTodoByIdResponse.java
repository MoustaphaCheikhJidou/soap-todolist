package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetTodoByIdResponse", propOrder = { "todo" })
@XmlRootElement(name = "getTodoByIdResponse", namespace = "http://example.com/soaptodolist/todo")
public class GetTodoByIdResponse {

    @XmlElement
    private Todo todo;

    public Todo getTodo() {
        return todo;
    }

    public void setTodo(Todo value) {
        this.todo = value;
    }
}
