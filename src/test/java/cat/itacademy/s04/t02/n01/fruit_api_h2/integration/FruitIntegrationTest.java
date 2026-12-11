package cat.itacademy.s04.t02.n01.fruit_api_h2.integration;

import cat.itacademy.s04.t02.n01.fruit_api_h2.FruitApiH2Application;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static cat.itacademy.s04.t02.n01.fruit_api_h2.utility.ResponseExtractor.extractResponse;
import static cat.itacademy.s04.t02.n01.fruit_api_h2.utility.ResponseExtractor.extractResponseList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ExtendWith(SpringExtension.class)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        classes = FruitApiH2Application.class)
@AutoConfigureMockMvc
public class FruitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FruitRepository fruitRepository;

    @BeforeEach
    void setUp() {
        fruitRepository.deleteAll();
    }

    @Test
    void givenCreateRequest_whenValid_thenReturnCreated() throws Exception {
        performPost("Apple", 10);
    }

    private FruitResponse performPost(String name, int weightInKilograms) throws Exception {
        ResultActions resultActions = mockMvc.perform(post("/api/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FruitCreateRequest(name, weightInKilograms))))
                .andExpect(status().isCreated());

        FruitResponse fruitResponse = extractResponse(resultActions, objectMapper, FruitResponse.class);

        assertPost(name, weightInKilograms, resultActions, fruitResponse);

        return fruitResponse;
    }

    private void assertPost(String name, int weightInKilograms, ResultActions resultActions, FruitResponse fruitResponse) throws Exception {
        resultActions.andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.weightInKilograms").value(weightInKilograms))
                .andExpect(jsonPath("$._links.self.href")
                        .value(Matchers.endsWith("/api/fruits/" + fruitResponse.id())))
                .andExpect(jsonPath("$._links.collection.href")
                        .value(Matchers.endsWith("/api/fruits")));
    }
    @Test
    void givenGetRequest_whenNotEmpty_thenReturnAll() throws Exception {
        FruitResponse firstFruitPost = performPost("Apple", 10);
        FruitResponse secondFruitPost = performPost("Oranges", 20);
        FruitResponse thirdFruitPost = performPost("Banana", 30);

        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());
        List<FruitResponse> fruitResponseList = extractResponseList(resultActions, objectMapper, FruitResponse.class, "/_embedded/fruitResponseList");
        resultActions.andExpect(jsonPath("$._embedded").exists());

        assertThat(fruitResponseList.size()).isEqualTo(3);
        assertThat(fruitResponseList.get(0)).isEqualTo(firstFruitPost);
        assertThat(fruitResponseList.get(1)).isEqualTo(secondFruitPost);
        assertThat(fruitResponseList.get(2)).isEqualTo(thirdFruitPost);
    }

    @Test
    void givenGetRequest_whenEmpty_thenReturnEmpty() throws Exception {
        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());
        resultActions.andExpect(jsonPath("$._embedded").doesNotExist());
    }
}
