package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;

import java.util.List;

public interface FruitService {

    FruitResponse saveFruit(FruitCreateRequest fruit);

    List<FruitResponse> getFruits();

    FruitResponse getFruit(Long id);
}
