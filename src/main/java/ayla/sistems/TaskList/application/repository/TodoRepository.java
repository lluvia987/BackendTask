package ayla.sistems.TaskList.application.repository;


import ayla.sistems.TaskList.application.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    Page<Todo> findByUserId(Long userId, Pageable pageable);

    Page<Todo> findByUserIdAndCompleted(Long userId, Boolean completed, Pageable pageable);

    @Query("SELECT t FROM Todo t WHERE t.user.id = :userId AND " +
            "(LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Todo> searchByUserIdAndKeyword(
            @Param("userId") Long userId,
            @Param("search") String search,
            Pageable pageable
    );

    Long countByUserId(Long userId);

    Long countByUserIdAndCompleted(Long userId, Boolean completed);
}