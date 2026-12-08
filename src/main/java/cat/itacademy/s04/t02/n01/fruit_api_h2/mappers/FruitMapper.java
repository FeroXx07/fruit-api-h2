package cat.itacademy.s04.t02.n01.fruit_api_h2.mappers;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FruitMapper {
    FruitResponse toResponse(Fruit fruit);
}
