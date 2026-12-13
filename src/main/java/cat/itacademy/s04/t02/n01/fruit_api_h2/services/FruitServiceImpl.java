package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitPutRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitAlreadyExists;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFound;
import cat.itacademy.s04.t02.n01.fruit_api_h2.mappers.FruitMapper;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FruitServiceImpl implements FruitService {

    private final FruitRepository fruitRepository;

    FruitServiceImpl(FruitMapper fruitMapper, FruitRepository fruitRepository) {
        this.fruitRepository = fruitRepository;
    }

    public Fruit saveFruit(FruitCreateRequest fruitCreateRequest) {

        if (fruitRepository.existsByNameIgnoreCase(fruitCreateRequest.name()))
        {
            throw new FruitAlreadyExists("Fruit with name: " + fruitCreateRequest.name() + " already exists");
        }

        Fruit fruit = new Fruit(fruitCreateRequest.name(), fruitCreateRequest.weightInKilograms());
        fruitRepository.save(fruit);
        return fruit;
    }

    @Override
    public List<Fruit> getFruits() {
        return List.copyOf(fruitRepository
                .findAll()
                .stream()
                .toList());
    }

    @Override
    public Fruit getFruit(Long id) {
        return fruitRepository
                .findById(id)
                .orElseThrow(() -> new FruitNotFound("Fruit Not Found"));
    }

    @Override
    public Fruit updateFruit(Long id, FruitPutRequest fruitPutRequest) {

        Fruit toModify = getFruit(id);

        toModify.setName(fruitPutRequest.name());
        toModify.setWeightInKilograms(fruitPutRequest.weightInKilograms());

        fruitRepository.save(toModify);

        return getFruit(id);
    }

    @Override
    public void deleteFruit(Long id) {
        if (!fruitRepository.existsById(id)){
            throw new FruitNotFound("Fruit Not Found");
        }
        fruitRepository.deleteById(id);
    }

}
