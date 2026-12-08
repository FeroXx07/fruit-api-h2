package cat.itacademy.s04.t02.n01.fruit_api_h2.repository;

import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FruitRepository extends JpaRepository<Fruit, Long> {

    boolean existsByNameIgnoreCase(String name);
}
