package cat.itacademy.s04.t02.n01.fruit_api_h2.service;

import cat.itacademy.s04.t02.n01.fruit_api_h2.BeanAnnotationValidator;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitPutRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitAlreadyExists;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFound;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.catchThrowable;
import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class FruitServiceTest {

    @Mock
    private FruitRepository fruitRepository;

//    private BeanAnnotationValidator validator = new BeanAnnotationValidator(
//            Validation.buildDefaultValidatorFactory().getValidator()
//    );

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

        Fruit result = fruitService.saveFruit(fruitCreateRequest);
        assertThat(result.getId()).isEqualTo(fruit.getId());
        assertThat(result.getName()).isEqualTo(fruit.getName());
        assertThat(result.getWeightInKilograms()).isEqualTo(fruit.getWeightInKilograms());
    }

    @Test
    void saveFruit_shouldThrowWhenNameAlreadyExists() {
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("Apple", 10);

        given(fruitRepository.existsByNameIgnoreCase("Apple"))
                .willReturn(true);

        Throwable thrownA = catchThrowable(() -> fruitService.saveFruit(fruitCreateRequest));
        then(thrownA)
                .isInstanceOf(FruitAlreadyExists.class);
    }

    @Test
    void getAllFruits_shouldCorrectlyReturnEmpty() {
        Throwable thrown  = catchThrowable(() -> fruitService.getFruits());
        assertThat(thrown).isNull();
        assertThat(fruitService.getFruits()).isEmpty();
    }

    @Test
    void getAllFruits_shouldCorrectlyReturnFruits() {
        List<Fruit> mockFruitList = List.of(
                new Fruit("Apple", 10),
                new Fruit("Banana", 20),
                new Fruit("Orange", 30)
        );

        given(fruitRepository.findAll()).willReturn(mockFruitList);

        List<Fruit> result = fruitService.getFruits();
        assertThat(result.size()).isEqualTo(mockFruitList.size());
        for (int i = 0; i < result.size(); i++) {
            assertThat(result.get(i).getId()).isEqualTo(mockFruitList.get(i).getId());
            assertThat(result.get(i).getName()).isEqualTo(mockFruitList.get(i).getName());
            assertThat(result.get(i).getWeightInKilograms()).isEqualTo(mockFruitList.get(i).getWeightInKilograms());
        }
    }

    @Test
    void getFruit_shouldReturnFruit() {
        Fruit toReturn = new Fruit("Apple", 10);

        given(fruitRepository.findById(toReturn.getId())).willReturn(Optional.of(toReturn));

        Fruit fruit = fruitService.getFruit(toReturn.getId());

        assertThat(fruit.getId()).isEqualTo(toReturn.getId());
        assertThat(fruit.getName()).isEqualTo(toReturn.getName());
        assertThat(fruit.getWeightInKilograms()).isEqualTo(toReturn.getWeightInKilograms());
    }

    @Test
    void getFruit_shouldThrowWhenNotFound() {
        given(fruitRepository.findById(1L)).willReturn(Optional.empty());
        Throwable thrown = catchThrowable(() -> fruitService.getFruit(1L));
        assertThat(thrown).isInstanceOf(FruitNotFound.class);
    }

    @Test
    void updateFruit_shouldThrowWhenNotFound() {
        given(fruitRepository.findById(1L)).willReturn(Optional.empty());
        Throwable thrown = catchThrowable(() -> fruitService.updateFruit(1L, new FruitPutRequest("Oranges", 20)));
        assertThat(thrown).isInstanceOf(FruitNotFound.class);
    }

    @Test
    void deleteFruit_shouldThrowWhenNotFound() {
        given(fruitRepository.existsById(1L)).willReturn(false);
        Throwable thrown = catchThrowable(() -> fruitService.deleteFruit(1L));
        assertThat(thrown).isInstanceOf(FruitNotFound.class);
    }

//    @Test
//    void updateFruit_shouldThrowWhenInvalidPutRequest() {
//        FruitPutRequest fruitPutRequestA = new FruitPutRequest("Apple", -10);
//        Throwable thrownA = catchThrowable(() -> enactJakartaValidation(fruitPutRequestA));
//        then(thrownA)
//                .isInstanceOf(ConstraintViolationException.class);
//
//        FruitPutRequest fruitPutRequestB = new FruitPutRequest("", 20);
//        Throwable thrownB = catchThrowable(() -> enactJakartaValidation(fruitPutRequestB));
//        then(thrownB)
//                .isInstanceOf(ConstraintViolationException.class);
//    }


//    private <T> void enactJakartaValidation(T model) {
//        validator.validate(model);
//    }
}
