package cat.itacademy.s04.t02.n01.fruit_api_h2.controllers;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.hateoas_assembler.FruitModelAssembler;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.services.FruitService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static cat.itacademy.s04.t02.n01.fruit_api_h2.utility.ResponseExtractor.extractResponse;
import static cat.itacademy.s04.t02.n01.fruit_api_h2.utility.ResponseExtractor.extractResponseList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(FruitModelAssembler.class)
@WebMvcTest(FruitController.class)
public class FruitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FruitService fruitService;

    private FruitCreateRequest fruitCreateRequest;

    @BeforeEach
    void setUp() {
        fruitCreateRequest = new FruitCreateRequest("Apple", 10);
        given(fruitService.saveFruit(fruitCreateRequest)).willReturn(new FruitResponse(1L, "Apple", 10));
    }

    @Test
    void givenCreateRequest_whenValid_thenReturnCreated() throws Exception {
        ResultActions resultActions = mockMvc.perform(post("/api/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fruitCreateRequest)))
                .andExpect(status().isCreated());

        FruitResponse fruitResponse = extractResponse(resultActions, objectMapper, FruitResponse.class);

        resultActions.andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Apple"))
                .andExpect(jsonPath("$.weightInKilograms").value(10))
                .andExpect(jsonPath("$._links.self.href")
                        .value(Matchers.endsWith("/api/fruits/" + fruitResponse.id())))
                .andExpect(jsonPath("$._links.collection.href")
                        .value(Matchers.endsWith("/api/fruits")));
    }

    @Test
    void givenCreateRequest_whenInvalid_thenReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FruitCreateRequest("", -10))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void givenGetRequest_whenNotEmpty_thenReturnAll() throws Exception {
        FruitResponse mockResponseA = new FruitResponse(1L, "Apple", 10);
        FruitResponse mockResponseB = new FruitResponse(2L, "Banana", 20);
        FruitResponse mockResponseC = new FruitResponse(3L, "Banana", 30);

        List<FruitResponse> mockResponseList = List.of(mockResponseA, mockResponseB, mockResponseC);

        given(fruitService.getFruits()).willReturn(mockResponseList);

        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());
        resultActions.andExpect(jsonPath("$._embedded").exists());
        resultActions.andExpect(jsonPath("$._links.self.href").value(Matchers.endsWith("/api/fruits")));

        List<FruitResponse> fruitResponseList = extractResponseList(resultActions, objectMapper, FruitResponse.class, "/_embedded/fruitResponseList");

        assertThat(fruitResponseList.size()).isEqualTo(3);
        assertThat(fruitResponseList.get(0)).isEqualTo(mockResponseA);
        assertThat(fruitResponseList.get(1)).isEqualTo(mockResponseB);
        assertThat(fruitResponseList.get(2)).isEqualTo(mockResponseC);
    }

    @Test
    void givenGetRequest_whenEmpty_thenReturnEmpty() throws Exception {
        given(fruitService.getFruits()).willReturn(List.of());

        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());
        resultActions.andExpect(jsonPath("$._embedded").doesNotExist());
    }
}
