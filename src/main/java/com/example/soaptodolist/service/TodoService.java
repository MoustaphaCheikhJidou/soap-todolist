package com.example.soaptodolist.service;

import com.example.soaptodolist.model.Todo;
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

    private static final String XML_FILE = "todos.xml";

    private List<Todo> loadTodos() {
        try {
            File file = new File(XML_FILE);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            JAXBContext context = JAXBContext.newInstance(TodoListWrapper.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            TodoListWrapper wrapper = (TodoListWrapper) unmarshaller.unmarshal(file);
            if (wrapper.getTodos() == null) {
                return new ArrayList<>();
            }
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

    public String add(String title) {
        List<Todo> todos = loadTodos();
        Todo todo = new Todo();
        todo.setId(todos.size() + 1);
        todo.setTitle(title);
        todo.setCompleted(false);
        todos.add(todo);
        saveTodos(todos);
        return "Todo ajouté";
    }

    public String update(int id, String title, boolean completed) {
        List<Todo> todos = loadTodos();
        for (Todo t : todos) {
            if (t.getId() == id) {
                t.setTitle(title);
                t.setCompleted(completed);
                saveTodos(todos);
                return "Todo mis à jour";
            }
        }
        return "Todo introuvable";
    }

    public String delete(int id) {
        List<Todo> todos = loadTodos();
        boolean removed = todos.removeIf(t -> t.getId() == id);
        if (removed) {
            saveTodos(todos);
            return "Todo supprimé";
        }
        return "Todo introuvable";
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
