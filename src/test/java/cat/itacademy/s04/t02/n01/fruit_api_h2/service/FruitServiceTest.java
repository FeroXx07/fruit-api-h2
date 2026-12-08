package cat.itacademy.s04.t02.n01.fruit_api_h2.service;

import cat.itacademy.s04.t02.n01.fruit_api_h2.BeanAnnotationValidator;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitAlreadyExists;
import cat.itacademy.s04.t02.n01.fruit_api_h2.mappers.FruitMapper;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import cat.itacademy.s04.t02.n01.fruit_api_h2.services.FruitServiceImpl;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class FruitServiceTest {

    @Mock
    private FruitRepository fruitRepository;

    @Spy
    private FruitMapper fruitMapper = Mappers.getMapper(FruitMapper.class);

    private BeanAnnotationValidator validator = new BeanAnnotationValidator(
            Validation.buildDefaultValidatorFactory().getValidator()
    );

    @InjectMocks
    private FruitServiceImpl fruitService;

    @Test
    void saveFruit_shouldCreateWhenValidRequest() {
        Fruit fruit = new Fruit("Apple", 10);
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("Apple", 10);

        given(fruitRepository.existsByNameIgnoreCase("Apple"))
                .willReturn(false);

        given(fruitRepository.save(any()))
                .willReturn(fruit);

        FruitResponse result = fruitService.saveFruit(fruitCreateRequest);
        assertThat(result.id()).isEqualTo(fruit.getId());
        assertThat(result.name()).isEqualTo(fruit.getName());
        assertThat(result.weightInKilograms()).isEqualTo(fruit.getWeightInKilograms());
    }

    @Test
    void saveFruit_shouldThrowWhenNameAlreadyExists() {
        Fruit fruit = new Fruit("Apple", 10);
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("Apple", 10);

        given(fruitRepository.existsByNameIgnoreCase("Apple"))
                .willReturn(true);

        Throwable thrownA = catchThrowable(() -> fruitService.saveFruit(fruitCreateRequest));
        then(thrownA)
                .isInstanceOf(FruitAlreadyExists.class);
    }

    @Test
    void saveFruit_shouldThrowWhenInvalidName() {
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("", 10);

        Throwable thrownA = catchThrowable(() -> enactJakartaValidation(fruitCreateRequest));
        then(thrownA)
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void saveFruit_shouldThrowWhenInvalidWeightInKilograms() {
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("Apple", -10);

        Throwable thrownA = catchThrowable(() -> enactJakartaValidation(fruitCreateRequest));
        then(thrownA)
                .isInstanceOf(ConstraintViolationException.class);
    }

    private <T> void enactJakartaValidation(T model) {
        validator.validate(model);
    }
}
