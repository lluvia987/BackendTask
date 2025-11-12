package ayla.sistems.TaskList.application.controller;


import ayla.sistems.TaskList.application.dtos.todo.TodoPageResponse;
import ayla.sistems.TaskList.application.dtos.todo.TodoRequest;
import ayla.sistems.TaskList.application.dtos.todo.TodoResponse;
import ayla.sistems.TaskList.application.entity.User;
import ayla.sistems.TaskList.application.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TodoController {

    @Autowired
    private TodoService todoService;

    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody TodoRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        TodoResponse todo = todoService.createTodo(request, user.getEmail());
        return new ResponseEntity<>(todo, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<TodoPageResponse> getTodos(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String search,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        TodoPageResponse todos = todoService.getTodos(
                user.getEmail(),
                page,
                limit,
                sortBy,
                order,
                completed,
                search
        );
        return ResponseEntity.ok(todos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        TodoResponse todo = todoService.getTodoById(id, user.getEmail());
        return ResponseEntity.ok(todo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        TodoResponse todo = todoService.updateTodo(id, request, user.getEmail());
        return ResponseEntity.ok(todo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        todoService.deleteTodo(id, user.getEmail());
        return ResponseEntity.noContent().build();
    }
}