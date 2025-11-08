package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetTodosResponse", propOrder = { "todos" })
@XmlRootElement(name = "getTodosResponse", namespace = "http://example.com/soaptodolist/todo")
public class GetTodosResponse {

    @XmlElement(name = "todos")
    private List<Todo> todos;

    public List<Todo> getTodos() {
        if (todos == null) {
            todos = new ArrayList<>();
        }
        return this.todos;
    }

    public void setTodos(List<Todo> todos) {
        this.todos = todos;
    }
}
