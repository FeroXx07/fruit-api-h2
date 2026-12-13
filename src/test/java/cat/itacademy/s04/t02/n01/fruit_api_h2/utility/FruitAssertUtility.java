package cat.itacademy.s04.t02.n01.fruit_api_h2.utility;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import org.hamcrest.Matchers;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class FruitAssertUtility {
    public static void assertRestComplianceSingleResponse(ResultActions resultActions, FruitResponse fruitResponse) throws Exception {
        resultActions.andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value(fruitResponse.name()))
                .andExpect(jsonPath("$.weightInKilograms").value(fruitResponse.weightInKilograms()))
                .andExpect(jsonPath("$._links.self.href").value(Matchers.endsWith("/api/fruits/" + fruitResponse.id())))
                .andExpect(jsonPath("$._links.collection.href").value(Matchers.endsWith("/api/fruits")));
    }

    public static void assertRestComplianceCollectionResponse(ResultActions resultActions) throws Exception {
        resultActions.andExpect(jsonPath("$._embedded").exists())
                .andExpect(jsonPath("$._links.self.href").value(Matchers.endsWith("/api/fruits")));
    }

    public static void assertResponseWithFruit(Fruit fruit, FruitResponse fruitResponse) {
        assertThat(fruit.getId()).isEqualTo(fruitResponse.id());
        assertThat(fruit.getName()).isEqualTo(fruitResponse.name());
        assertThat(fruit.getWeightInKilograms()).isEqualTo(fruitResponse.weightInKilograms());
    }
}
