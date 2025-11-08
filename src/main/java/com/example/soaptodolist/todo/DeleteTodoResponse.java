package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeleteTodoResponse", propOrder = { "success" })
@XmlRootElement(name = "deleteTodoResponse", namespace = "http://example.com/soaptodolist/todo")
public class DeleteTodoResponse {

    @XmlElement(required = true)
    private boolean success;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean value) {
        this.success = value;
    }
}
