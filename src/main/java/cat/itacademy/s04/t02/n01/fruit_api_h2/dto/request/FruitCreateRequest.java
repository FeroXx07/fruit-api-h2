package cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record FruitCreateRequest(@NotBlank String name, @PositiveOrZero int weightInKilograms) {
}
