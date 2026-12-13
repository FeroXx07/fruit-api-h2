package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitAlreadyExists;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFound;
import cat.itacademy.s04.t02.n01.fruit_api_h2.mappers.FruitMapper;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FruitServiceImpl implements FruitService {

    private final FruitMapper fruitMapper;
    private final FruitRepository fruitRepository;

    FruitServiceImpl(FruitMapper fruitMapper, FruitRepository fruitRepository) {
        this.fruitMapper = fruitMapper;
        this.fruitRepository = fruitRepository;
    }

    public FruitResponse saveFruit(FruitCreateRequest fruitCreateRequest) {

        if (fruitRepository.existsByNameIgnoreCase(fruitCreateRequest.name()))
        {
            throw new FruitAlreadyExists("Fruit with name: " + fruitCreateRequest.name() + " already exists");
        }

        Fruit fruit = new Fruit(fruitCreateRequest.name(), fruitCreateRequest.weightInKilograms());
        fruitRepository.save(fruit);
        return fruitMapper.toResponse(fruit);
    }

    @Override
    public List<FruitResponse> getFruits() {
        return List.copyOf(fruitRepository
                .findAll()
                .stream()
                .map(fruitMapper::toResponse)
                .toList());
    }

    @Override
    public FruitResponse getFruit(Long id) {
        return fruitRepository
                .findById(id)
                .map(fruitMapper::toResponse)
                .orElseThrow(() -> new FruitNotFound("Fruit Not Found"));
    }
}
