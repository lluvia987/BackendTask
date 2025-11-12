package ayla.sistems.TaskList.application.dtos.todo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoPageResponse {
    private List<TodoResponse> data;
    private int page;
    private int limit;
    private long total;
    private int totalPages;
}