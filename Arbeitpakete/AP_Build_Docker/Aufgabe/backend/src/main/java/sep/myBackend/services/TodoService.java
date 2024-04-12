package sep.myBackend.services;

import org.springframework.stereotype.Service;
import sep.myBackend.data.Todo;
import sep.myBackend.repositories.TodoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TodoService {

    private TodoRepository repo;

    public TodoService(TodoRepository repository){
        this.repo = repository;
    }



    public List<Todo> getAllTodos() {

        List<Todo> todos = new ArrayList<>();

        var x = repo.findAll();
        x.forEach(todo -> todos.add(todo));

        return todos;
    }

    public void addTodo(Todo todo) {
        repo.save(todo);
    }

    public boolean editTodo(Todo todo, Long id) {
        var toEdit = repo.findById(id);

        if (!toEdit.isPresent()) return false;

        toEdit.map( x -> {
            x.setTitle(todo.getTitle());
            x.setDescription(todo.getDescription());
            x.setPriority(todo.getPriority());
            x.setCompleted(todo.isCompleted());
            return true;
        });

        return true;
    }

    public boolean delete(Long id) {

        var x = repo.findById(id);

        if (x.isPresent()){
            repo.delete(x.get());
            return true;
        }
        return false;
    }
}
