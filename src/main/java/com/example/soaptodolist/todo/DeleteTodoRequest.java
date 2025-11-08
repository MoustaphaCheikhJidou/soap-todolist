package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeleteTodoRequest", propOrder = { "id" })
@XmlRootElement(name = "deleteTodoRequest", namespace = "http://example.com/soaptodolist/todo")
public class DeleteTodoRequest {

    @XmlElement(required = true)
    private long id;

    public long getId() {
        return id;
    }

    public void setId(long value) {
        this.id = value;
    }
}
