package cat.itacademy.s04.t02.n01.fruit_api_h2.integration;

import cat.itacademy.s04.t02.n01.fruit_api_h2.FruitApiH2Application;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitPutRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.ApiError;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFound;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import cat.itacademy.s04.t02.n01.fruit_api_h2.utility.FruitAssertUtility;
import cat.itacademy.s04.t02.n01.fruit_api_h2.utility.ResponseExtractor;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.crossstore.ChangeSetPersister;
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
import static org.assertj.core.api.BDDAssertions.catchThrowable;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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

    @Test
    void givenCreateRequest_whenInvalid_thenReturnBadRequest() throws Exception {
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("", -10);

        mockMvc.perform(post("/api/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fruitCreateRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void givenGetAllRequest_whenNotEmpty_thenReturnAll() throws Exception {
        FruitResponse firstFruitPost = performPost("Apple", 10);
        FruitResponse secondFruitPost = performPost("Oranges", 20);
        FruitResponse thirdFruitPost = performPost("Banana", 30);

        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());

        List<FruitResponse> getAllResponseList = extractResponseList(resultActions, objectMapper, FruitResponse.class, "/_embedded/fruitResponseList");

        resultActions.andExpect(jsonPath("$._embedded").exists());

        FruitAssertUtility.assertRestComplianceCollectionResponse(resultActions);
        assertThat(getAllResponseList.size()).isEqualTo(3);
        assertThat(getAllResponseList.get(0)).isEqualTo(firstFruitPost);
        assertThat(getAllResponseList.get(1)).isEqualTo(secondFruitPost);
        assertThat(getAllResponseList.get(2)).isEqualTo(thirdFruitPost);
    }

    @Test
    void givenGetAllRequest_whenEmpty_thenReturnEmpty() throws Exception {
        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());
        resultActions.andExpect(jsonPath("$._embedded").doesNotExist());
    }

    @Test
    void givenGetByIdRequest_whenExists_thenReturnFound() throws Exception {
        performPost("Apple", 10);
        FruitResponse secondFruitPost = performPost("Oranges", 20);
        performPost("Banana", 30);

        ResultActions resultActions = mockMvc.perform(get("/api/fruits/" + secondFruitPost.id())).andExpect(status().isOk());
        FruitAssertUtility.assertRestComplianceSingleResponse(resultActions, secondFruitPost);
    }

    @Test
    void givenGetByIdRequest_whenNotExists_thenReturnNotFound() throws Exception {
        ResultActions resultActions = mockMvc.perform(get("/api/fruits/1")).andExpect(status().isNotFound());
        ApiError apiError = extractResponse(resultActions, objectMapper, ApiError.class);
        assertThat(apiError.message()).contains("FRUIT_NOT_FOUND");
    }

    @Test
    void givenPutRequest_whenValid_thenReturnUpdated() throws Exception {
        FruitResponse firstFruitPost = performPost("Apple", 10);
        performPost("Oranges", 20);

        FruitPutRequest putRequest = new FruitPutRequest("Banana", 30);
        ResultActions resultActions = mockMvc.perform(put("/api/fruits/" + firstFruitPost.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(putRequest)));

        FruitAssertUtility.assertRestComplianceSingleResponse(resultActions, new FruitResponse(firstFruitPost.id(), putRequest.name(), putRequest.weightInKilograms()));
    }

    @Test
    void givenPutRequest_whenNotExists_thenReturnNotFound() throws Exception {
        FruitPutRequest putRequest = new FruitPutRequest("Banana", 30);
        mockMvc.perform(put("/api/fruits/" + 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(putRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void givenPutRequest_whenInvalid_thenReturnBadRequest() throws Exception {
        FruitPutRequest putRequest = new FruitPutRequest("", -3);
        mockMvc.perform(put("/api/fruits/" + 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(putRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void givenDeleteRequest_whenValid_thenReturnNoContent() throws Exception {
        FruitResponse postResponse = performPost("Apple", 10);

        mockMvc.perform(delete("/api/fruits/" + postResponse.id()))
                .andExpect(status().isNoContent());
    }

    @Test
    void givenDeleteRequest_whenNotExists_thenReturnNotFound() throws Exception {
        ResultActions resultActions = mockMvc.perform(delete("/api/fruits/1")).andExpect(status().isNotFound());
        ApiError apiError = extractResponse(resultActions, objectMapper, ApiError.class);
        assertThat(apiError.message()).contains("FRUIT_NOT_FOUND");
    }

    private FruitResponse performPost(String name, int weightInKilograms) throws Exception {
        ResultActions resultActions = mockMvc.perform(post("/api/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FruitCreateRequest(name, weightInKilograms))))
                .andExpect(status().isCreated());

        FruitResponse postResponse = extractResponse(resultActions, objectMapper, FruitResponse.class);

        FruitAssertUtility.assertRestComplianceSingleResponse(resultActions, postResponse);

        return postResponse;
    }
}
