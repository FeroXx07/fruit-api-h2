package cat.itacademy.s04.t02.n01.fruit_api_h2.controllers;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitPutRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.hateoas_assembler.FruitModelAssembler;
import cat.itacademy.s04.t02.n01.fruit_api_h2.mappers.FruitMapper;
import cat.itacademy.s04.t02.n01.fruit_api_h2.services.FruitService;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/fruits")
public class FruitController {

    private final FruitService fruitService;
    private final FruitModelAssembler fruitModelAssembler;
    private final FruitMapper fruitMapper;

    public FruitController(FruitService fruitService, FruitModelAssembler fruitModelAssembler, FruitMapper fruitMapper) {
        this.fruitService = fruitService;
        this.fruitModelAssembler = fruitModelAssembler;
        this.fruitMapper = fruitMapper;
    }

    @PostMapping()
    public ResponseEntity<EntityModel<FruitResponse>> post(@RequestBody FruitCreateRequest createRequestValue) {

        FruitResponse response = fruitMapper.toResponse(fruitService.saveFruit(createRequestValue));

        EntityModel<FruitResponse> model = fruitModelAssembler.toModel(response);

        URI location = model.getRequiredLink(IanaLinkRelations.SELF).toUri();

        return ResponseEntity.created(location).body(model);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<FruitResponse>> get(@PathVariable Long id) {

        FruitResponse response = fruitMapper.toResponse(fruitService.getFruit(id));

        EntityModel<FruitResponse> model = fruitModelAssembler.toModel(response);

        return ResponseEntity.ok(model);
    }

    @GetMapping()
    public ResponseEntity<CollectionModel<EntityModel<FruitResponse>>> getAllFruits() {

        List<FruitResponse> responseList = fruitService.getFruits().stream().map(fruitMapper::toResponse).toList();

        CollectionModel<EntityModel<FruitResponse>> model = fruitModelAssembler.toCollectionModel(responseList);

        return ResponseEntity.ok(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<FruitResponse>> put(@PathVariable Long id, @Valid @RequestBody FruitPutRequest putRequestValue) {

        FruitResponse response = fruitMapper.toResponse(fruitService.updateFruit(id, putRequestValue));

        EntityModel<FruitResponse> model = fruitModelAssembler.toModel(response);

        return ResponseEntity.ok(model);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<EntityModel<FruitResponse>> delete(@PathVariable Long id) {
        fruitService.deleteFruit(id);

        return ResponseEntity.noContent().build();
    }
}
