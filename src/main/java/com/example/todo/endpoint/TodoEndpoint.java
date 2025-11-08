package com.example.todo.endpoint;

import com.example.todo.model.Todo;
import com.example.todo.service.TodoService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@WebService(serviceName = "TodoService", targetNamespace = "http://endpoint.todo.example.com/")
@Component
public class TodoEndpoint {

    @Autowired
    private TodoService service;

    @WebMethod
    public List<Todo> getAll() {
        return service.findAll();
    }

    @WebMethod
    public Todo getById(@WebParam(name = "id") int id) {
        return service.findById(id);
    }

    @WebMethod
    public String addTodo(@WebParam(name = "title") String title) {
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setCompleted(false);
        return service.add(todo);
    }

    @WebMethod
    public String updateTodo(
            @WebParam(name = "id") int id,
            @WebParam(name = "title") String title,
            @WebParam(name = "isCompleted") boolean isCompleted
    ) {
        Todo todo = new Todo();
        todo.setId(id);
        todo.setTitle(title);
        todo.setCompleted(isCompleted);
        return service.update(todo);
    }

    @WebMethod
    public String deleteTodo(@WebParam(name = "id") int id) {
        return service.delete(id);
    }
}
