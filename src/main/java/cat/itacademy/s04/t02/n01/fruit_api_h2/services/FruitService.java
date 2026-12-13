package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitPutRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;

import java.util.List;

public interface FruitService {

    Fruit saveFruit(FruitCreateRequest fruitCreateRequest);

    List<Fruit> getFruits();

    Fruit getFruit(Long id);

    Fruit updateFruit(Long id, FruitPutRequest fruitPutRequest);

    void deleteFruit(Long id);
}
