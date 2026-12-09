package cat.itacademy.s04.t02.n01.fruit_api_h2.hateoas_assembler;

import cat.itacademy.s04.t02.n01.fruit_api_h2.controllers.FruitController;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class FruitModelAssembler implements RepresentationModelAssembler<FruitResponse, EntityModel<FruitResponse>> {

    @Override
    public EntityModel<FruitResponse> toModel(FruitResponse entity) {
        EntityModel<FruitResponse> model = EntityModel.of(
                entity
        );

        model.add(linkTo(methodOn(FruitController.class)
                .get(entity.id()))
                .withSelfRel());

        model.add(linkTo(methodOn(FruitController.class)
                .getAllFruits())
                .withRel("collection"));

        return model;
    }
}
