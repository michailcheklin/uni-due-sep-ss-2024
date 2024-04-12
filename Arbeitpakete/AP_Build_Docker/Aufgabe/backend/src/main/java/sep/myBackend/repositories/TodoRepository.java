package sep.myBackend.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import sep.myBackend.data.Todo;

@Repository
public interface TodoRepository extends CrudRepository<Todo, Long> {
}
