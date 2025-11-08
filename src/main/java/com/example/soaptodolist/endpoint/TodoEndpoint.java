package com.example.soaptodolist.endpoint;

import com.example.soaptodolist.repository.TodoRepository;
import com.example.soaptodolist.todo.*;
import org.springframework.stereotype.Component;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.List;

@Endpoint
@Component
public class TodoEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/soaptodolist/todo";

    private final TodoRepository repository;

    public TodoEndpoint(TodoRepository repository) {
        this.repository = repository;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getTodosRequest")
    @ResponsePayload
    public GetTodosResponse getTodos(@RequestPayload GetTodosRequest request) {
        List<Todo> all = repository.findAll();
        GetTodosResponse response = new GetTodosResponse();
        response.getTodos().addAll(all);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getTodoByIdRequest")
    @ResponsePayload
    public GetTodoByIdResponse getTodoById(@RequestPayload GetTodoByIdRequest request) {
        Todo todo = repository.findById(request.getId());
        GetTodoByIdResponse response = new GetTodoByIdResponse();
        response.setTodo(todo);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "createTodoRequest")
    @ResponsePayload
    public CreateTodoResponse create(@RequestPayload CreateTodoRequest request) {
        Todo created = repository.create(request.getTitle(), request.getDescription());
        CreateTodoResponse response = new CreateTodoResponse();
        response.setTodo(created);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateTodoRequest")
    @ResponsePayload
    public UpdateTodoResponse update(@RequestPayload UpdateTodoRequest request) {
        Todo updated = repository.update(
                request.getId(),
                request.getTitle(),
                request.getDescription(),
                request.isCompleted()
        );
        UpdateTodoResponse response = new UpdateTodoResponse();
        response.setTodo(updated);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "deleteTodoRequest")
    @ResponsePayload
    public DeleteTodoResponse delete(@RequestPayload DeleteTodoRequest request) {
        boolean success = repository.delete(request.getId());
        DeleteTodoResponse response = new DeleteTodoResponse();
        response.setSuccess(success);
        return response;
    }
}
