package com.example.soaptodolist.repository;

import com.example.soaptodolist.todo.Todo;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TodoRepository {

    private final Map<Long, Todo> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public TodoRepository() {
        Todo sample = new Todo();
        sample.setId(idGenerator.getAndIncrement());
        sample.setTitle("Tâche d'exemple");
        sample.setDescription("Ceci est une tâche de démonstration.");
        sample.setCompleted(false);
        storage.put(sample.getId(), sample);
    }

    public List<Todo> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Todo findById(long id) {
        return storage.get(id);
    }

    public Todo create(String title, String description) {
        Todo t = new Todo();
        t.setId(idGenerator.getAndIncrement());
        t.setTitle(title);
        t.setDescription(description);
        t.setCompleted(false);
        storage.put(t.getId(), t);
        return t;
    }

    public Todo update(long id, String title, String description, boolean completed) {
        Todo existing = storage.get(id);
        if (existing == null) {
            return null;
        }
        existing.setTitle(title);
        existing.setDescription(description);
        existing.setCompleted(completed);
        return existing;
    }

    public boolean delete(long id) {
        return storage.remove(id) != null;
    }
}
