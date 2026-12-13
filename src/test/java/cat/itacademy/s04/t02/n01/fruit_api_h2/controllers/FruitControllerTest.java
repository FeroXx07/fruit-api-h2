package cat.itacademy.s04.t02.n01.fruit_api_h2.controllers;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitPutRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFound;
import cat.itacademy.s04.t02.n01.fruit_api_h2.hateoas_assembler.FruitModelAssembler;
import cat.itacademy.s04.t02.n01.fruit_api_h2.mappers.FruitMapperImpl;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.services.FruitService;
import cat.itacademy.s04.t02.n01.fruit_api_h2.utility.FruitAssertUtility;
import org.hamcrest.Matchers;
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
import static org.assertj.core.api.BDDAssertions.catchThrowable;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import({FruitModelAssembler.class,
        FruitMapperImpl.class})
@WebMvcTest(FruitController.class)
public class FruitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FruitService fruitService;

    @Test
    void givenCreateRequest_whenValid_thenReturnCreated() throws Exception {
        Fruit toReturn = createFruit(1L, "Apple", 10);
        FruitCreateRequest fruitCreateRequest = new FruitCreateRequest("Apple", 10);

        given(fruitService.saveFruit(fruitCreateRequest)).willReturn(toReturn);

        ResultActions resultActions = mockMvc.perform(post("/api/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fruitCreateRequest)))
                .andExpect(status().isCreated());

        FruitResponse fruitResponse = extractResponse(resultActions, objectMapper, FruitResponse.class);

        FruitAssertUtility.assertResponseWithFruit(toReturn, fruitResponse);
        FruitAssertUtility.assertRestComplianceSingleResponse(resultActions, fruitResponse);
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
        Fruit mockFruitA = createFruit(1L, "Apple", 10);
        Fruit mockFruitB = createFruit(2L, "Orange", 20);
        Fruit mockFruitC = createFruit(3L, "Banana", 30);

        List<Fruit> mockFruitList = List.of(mockFruitA, mockFruitB, mockFruitC);

        given(fruitService.getFruits()).willReturn(mockFruitList);

        ResultActions resultActions = mockMvc.perform(get("/api/fruits"))
                .andExpect(status().isOk());

        List<FruitResponse> fruitResponseList = extractResponseList(resultActions, objectMapper, FruitResponse.class, "/_embedded/fruitResponseList");

        FruitAssertUtility.assertRestComplianceCollectionResponse(resultActions);
        assertThat(fruitResponseList.size()).isEqualTo(3);
        FruitAssertUtility.assertResponseWithFruit(mockFruitA, fruitResponseList.get(0));
        FruitAssertUtility.assertResponseWithFruit(mockFruitB, fruitResponseList.get(1));
        FruitAssertUtility.assertResponseWithFruit(mockFruitC, fruitResponseList.get(2));
    }

    @Test
    void givenGetAllRequest_whenEmpty_thenReturnEmpty() throws Exception {
        given(fruitService.getFruits()).willReturn(List.of());

        ResultActions resultActions = mockMvc.perform(get("/api/fruits")).andExpect(status().isOk());

        resultActions.andExpect(jsonPath("$._embedded").doesNotExist());
    }

    @Test
    void givenGetByIdRequest_whenExists_thenReturnFound() throws Exception {
        Fruit toReturn = createFruit(1L, "Apple", 10);

        FruitResponse toReturnResponse = new FruitResponse(toReturn.getId(), "Apple", 10);

        given(fruitService.getFruit(toReturn.getId()))
                .willReturn(toReturn);

        ResultActions resultActions = mockMvc.perform(get("/api/fruits/" + toReturn.getId()))
                .andExpect(status().isOk());

        FruitAssertUtility.assertRestComplianceSingleResponse(resultActions, toReturnResponse);
        FruitAssertUtility.assertResponseWithFruit(toReturn, toReturnResponse);
    }

    @Test
    void givenGetByIdRequest_whenNotExists_thenReturnNotFound() throws Exception {
        given(fruitService.getFruit(1L)).willThrow(new FruitNotFound("Fruit Not Found"));
        ResultActions resultActions = mockMvc.perform(get("/api/fruits/1")).andExpect(status().isNotFound());
        Throwable thrown  = catchThrowable(() -> fruitService.getFruit(1L));
        assertThat(thrown).isInstanceOf(FruitNotFound.class);
    }

    @Test
    void givenPutRequest_whenValid_thenReturnUpdated() throws Exception {
        Fruit toReturn = createFruit(1L, "Banana", 30);
        FruitPutRequest putRequest = new FruitPutRequest("Banana", 30);

        given(fruitService.updateFruit(1L, putRequest)).willReturn(toReturn);

        ResultActions resultActions = mockMvc.perform(put("/api/fruits/" + 1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(putRequest)));

        FruitResponse putResponse = extractResponse(resultActions, objectMapper, FruitResponse.class);

        FruitAssertUtility.assertResponseWithFruit(toReturn, putResponse);
        FruitAssertUtility.assertRestComplianceSingleResponse(resultActions, new FruitResponse(1L, putRequest.name(), putRequest.weightInKilograms()));
    }

    @Test
    void givenPutRequest_whenNotExists_thenReturnNotFound() throws Exception {
        FruitPutRequest putRequest = new FruitPutRequest("Banana", 30);

        given(fruitService.updateFruit(1L, putRequest)).willThrow(new FruitNotFound("Fruit Not Found"));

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

    private Fruit createFruit(Long id, String name, int weightInKilograms) {
        Fruit toReturn = new Fruit(name, weightInKilograms);
        toReturn.setId(id);
        return toReturn;
    }


}
