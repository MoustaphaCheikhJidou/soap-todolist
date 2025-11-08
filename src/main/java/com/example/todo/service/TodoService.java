package com.example.todo.service;

import com.example.todo.model.Todo;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class TodoService {

    private static final String XML_FILE = "src/main/resources/todos.xml";

    private List<Todo> loadTodos() {
        try {
            JAXBContext context = JAXBContext.newInstance(TodoListWrapper.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            TodoListWrapper wrapper = (TodoListWrapper) unmarshaller.unmarshal(new File(XML_FILE));
            return wrapper.getTodos();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void saveTodos(List<Todo> todos) {
        try {
            JAXBContext context = JAXBContext.newInstance(TodoListWrapper.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.marshal(new TodoListWrapper(todos), new File(XML_FILE));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Todo> findAll() {
        return loadTodos();
    }

    public Todo findById(int id) {
        return loadTodos().stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public String add(Todo todo) {
        List<Todo> todos = loadTodos();
        todo.setId(todos.size() + 1);
        todos.add(todo);
        saveTodos(todos);
        return "Todo ajouté avec succès";
    }

    public String update(Todo todo) {
        List<Todo> todos = loadTodos();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId() == todo.getId()) {
                todos.set(i, todo);
                saveTodos(todos);
                return "Todo mis à jour";
            }
        }
        return "Todo non trouvé";
    }

    public String delete(int id) {
        List<Todo> todos = loadTodos();
        boolean removed = todos.removeIf(t -> t.getId() == id);
        saveTodos(todos);
        return removed ? "Supprimé avec succès" : "Non trouvé";
    }

    @XmlRootElement(name = "todos")
    public static class TodoListWrapper {
        private List<Todo> todos;

        public TodoListWrapper() {
        }

        public TodoListWrapper(List<Todo> todos) {
            this.todos = todos;
        }

        @XmlElement(name = "todo")
        public List<Todo> getTodos() {
            return todos;
        }

        public void setTodos(List<Todo> todos) {
            this.todos = todos;
        }
    }
}
