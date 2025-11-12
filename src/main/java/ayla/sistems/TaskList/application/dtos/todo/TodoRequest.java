package ayla.sistems.TaskList.application.dtos.todo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

// DTO para crear/actualizar Todo
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoRequest {
    @NotBlank(message = "El título es obligatorio")
    @Size(min = 1, max = 200)
    private String title;

    @Size(max = 1000)
    private String description;

    private Boolean completed;
}
