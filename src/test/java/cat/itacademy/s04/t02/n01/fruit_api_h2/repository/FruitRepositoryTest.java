package cat.itacademy.s04.t02.n01.fruit_api_h2.repository;

import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class FruitRepositoryTest {

    @Autowired
    private FruitRepository fruitRepository;
    
    @BeforeEach
    void beforeEach() {
        fruitRepository.deleteAll();
        List<Fruit> list = fruitRepository.findAll();
        assertThat(list.size()).isEqualTo(0);
    }

    @Test
    void testCreateFruit() {
        Fruit fruit = new Fruit("Apple", 10);
        fruitRepository.save(fruit);
        List<Fruit> list = fruitRepository.findAll();
        assertThat(list.size()).isEqualTo(1);
        assertThat(list.getFirst().getName()).isEqualTo("Apple");
        assertThat(list.getFirst().getWeightInKilograms()).isEqualTo(10);
    }

    @Test
    void testReadFruit() {
        Fruit fruitA = new Fruit("Apple", 10);
        Fruit fruitB = new Fruit("Oranges", 20);
        Fruit fruitC = new Fruit("Watermelon", 8);

        fruitRepository.save(fruitA);
        fruitRepository.save(fruitB);
        fruitRepository.save(fruitC);

        Fruit result = fruitRepository.getReferenceById(fruitB.getId());
        assertThat(result).isEqualTo(fruitB);
    }

    @Test
    void testUpdateFruit() {
        Fruit fruitA = new Fruit("Apple", 10);
        Fruit fruitB = new Fruit("Oranges", 20);
        Fruit fruitC = new Fruit("Watermelon", 8);

        fruitRepository.save(fruitA);
        fruitRepository.save(fruitB);
        fruitRepository.save(fruitC);

        Fruit toModify = fruitRepository.getReferenceById(fruitB.getId());
        toModify.setWeightInKilograms(50);
        Fruit result = fruitRepository.save(toModify);
        assertThat(result.getName()).isEqualTo("Oranges");
        assertThat(result.getWeightInKilograms()).isEqualTo(50);
    }

    @Test
    void testDeleteFruit() {
        Fruit fruitA = new Fruit("Apple", 10);
        Fruit fruitB = new Fruit("Oranges", 20);
        Fruit fruitC = new Fruit("Watermelon", 8);

        fruitRepository.save(fruitA);
        fruitRepository.save(fruitB);
        fruitRepository.save(fruitC);
        fruitRepository.delete(fruitA);

        List<Fruit> list = fruitRepository.findAll();
        assertThat(list.size()).isEqualTo(2);
        assertThat(list.get(0).getName()).isEqualTo("Oranges");
        assertThat(list.get(1).getName()).isEqualTo("Watermelon");
    }

    @Test
    void givenFruit_WhenNameAlreadyExists_ReturnTrue() {
        fruitRepository.save(new Fruit("Apple", 10));
        boolean exists = fruitRepository.existsByNameIgnoreCase("Apple");
        assertThat(exists).isTrue();
    }
}
