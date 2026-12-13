package cat.itacademy.s04.t02.n01.fruit_api_h2.controllers;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.request.FruitCreateRequest;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import cat.itacademy.s04.t02.n01.fruit_api_h2.hateoas_assembler.FruitModelAssembler;
import cat.itacademy.s04.t02.n01.fruit_api_h2.services.FruitService;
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

    public FruitController(FruitService fruitService, FruitModelAssembler fruitModelAssembler) {
        this.fruitService = fruitService;
        this.fruitModelAssembler = fruitModelAssembler;
    }

    @PostMapping()
    public ResponseEntity<EntityModel<FruitResponse>> post(@RequestBody FruitCreateRequest requestValue) {

        FruitResponse response = fruitService.saveFruit(requestValue);

        EntityModel<FruitResponse> model = fruitModelAssembler.toModel(response);

        URI location = model.getRequiredLink(IanaLinkRelations.SELF).toUri();

        return ResponseEntity.created(location).body(model);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<FruitResponse>> get(@PathVariable Long id) {

        FruitResponse response = fruitService.getFruit(id);

        EntityModel<FruitResponse> model = fruitModelAssembler.toModel(response);

        return ResponseEntity.ok(model);
    }

    @GetMapping()
    public ResponseEntity<CollectionModel<EntityModel<FruitResponse>>> getAllFruits() {

        List<FruitResponse> responseList = fruitService.getFruits();

        CollectionModel<EntityModel<FruitResponse>> model = fruitModelAssembler.toCollectionModel(responseList);

        return ResponseEntity.ok(model);
    }

}
