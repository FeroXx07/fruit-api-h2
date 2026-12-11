package cat.itacademy.s04.t02.n01.fruit_api_h2.hateoas_assembler;

import cat.itacademy.s04.t02.n01.fruit_api_h2.controllers.FruitController;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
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
                .withRel(IanaLinkRelations.COLLECTION));

        return model;
    }

    @Override
    public CollectionModel<EntityModel<FruitResponse>> toCollectionModel(Iterable<? extends FruitResponse> entities) {
        CollectionModel<EntityModel<FruitResponse>> collectionModel =
                RepresentationModelAssembler.super.toCollectionModel(entities);

        collectionModel.add(linkTo(methodOn(FruitController.class)
                .getAllFruits())
                .withSelfRel());

        return collectionModel;
    }
}
