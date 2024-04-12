package sep.myBackend.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sep.myBackend.data.Todo;
import sep.myBackend.services.TodoService;

import java.util.List;

@RestController
public class TodoController {

    private TodoService service;

    public TodoController(TodoService service){
        this.service = service;
    }

    @GetMapping(path = "todos")
    public ResponseEntity<List<Todo>> allTodos() {
        System.out.println("HI AUS GET");
        return new ResponseEntity(service.getAllTodos(), HttpStatus.OK);
    }

    @PostMapping(path = "todos/add")
    public ResponseEntity<List<Todo>> addTodo(@RequestBody Todo todo) {
        System.out.println("hi aus post");
        service.addTodo(todo);
        return new ResponseEntity<>(service.getAllTodos(), HttpStatus.OK);
    }


    @PutMapping(path =  "todos/{id}")
    public ResponseEntity<List<Todo>> editTodo(@RequestBody Todo todo, @PathVariable Long id){
        return service.editTodo(todo, id) ? new ResponseEntity<>(service.getAllTodos(), HttpStatus.OK) : new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    @DeleteMapping(path = "todos/{id}")
    public ResponseEntity<List<Todo>> deleteTodo(@PathVariable Long id){
        System.out.println("hi aus DEL");
        return service.delete(id) ? new ResponseEntity<>(service.getAllTodos(), HttpStatus.OK) : new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }


}
