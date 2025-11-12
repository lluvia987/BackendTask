package ayla.sistems.TaskList.application.service;


import ayla.sistems.TaskList.application.dtos.todo.TodoPageResponse;
import ayla.sistems.TaskList.application.dtos.todo.TodoRequest;
import ayla.sistems.TaskList.application.dtos.todo.TodoResponse;
import ayla.sistems.TaskList.application.entity.Todo;
import ayla.sistems.TaskList.application.entity.User;
import ayla.sistems.TaskList.application.repository.TodoRepository;
import ayla.sistems.TaskList.application.repository.UserRepository;
import ayla.sistems.TaskList.common.exceptions.ResourceNotFoundException;
import ayla.sistems.TaskList.common.exceptions.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TodoService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public TodoResponse createTodo(TodoRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(request.getCompleted() != null ? request.getCompleted() : false);
        todo.setUser(user);

        Todo savedTodo = todoRepository.save(todo);
        return mapToResponse(savedTodo);
    }

    @Transactional
    public TodoResponse updateTodo(Long id, TodoRequest request, String userEmail) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con id: " + id));

        if (!todo.getUser().getEmail().equals(userEmail)) {
            throw new UnauthorizedException("No tienes permiso para actualizar esta tarea");
        }

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }

        Todo updatedTodo = todoRepository.save(todo);
        return mapToResponse(updatedTodo);
    }

    @Transactional
    public void deleteTodo(Long id, String userEmail) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con id: " + id));

        if (!todo.getUser().getEmail().equals(userEmail)) {
            throw new UnauthorizedException("No tienes permiso para eliminar esta tarea");
        }

        todoRepository.delete(todo);
    }

    @Transactional(readOnly = true)
    public TodoPageResponse getTodos(
            String userEmail,
            int page,
            int limit,
            String sortBy,
            String order,
            Boolean completed,
            String search
    ) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Sort sort = Sort.by(
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy
        );
        Pageable pageable = PageRequest.of(page - 1, limit, sort);

        Page<Todo> todoPage;

        if (search != null && !search.isEmpty()) {
            todoPage = todoRepository.searchByUserIdAndKeyword(user.getId(), search, pageable);
        } else if (completed != null) {
            todoPage = todoRepository.findByUserIdAndCompleted(user.getId(), completed, pageable);
        } else {
            todoPage = todoRepository.findByUserId(user.getId(), pageable);
        }

        List<TodoResponse> todos = todoPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new TodoPageResponse(
                todos,
                page,
                limit,
                todoPage.getTotalElements(),
                todoPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id, String userEmail) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con id: " + id));

        if (!todo.getUser().getEmail().equals(userEmail)) {
            throw new UnauthorizedException("No tienes permiso para ver esta tarea");
        }

        return mapToResponse(todo);
    }

    private TodoResponse mapToResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.getCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}