package cat.itacademy.s04.t02.n01.fruit_api_h2.controllers;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.response.FruitResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/fruits")
public class FruitController {

    @PostMapping("/")
    public ResponseEntity<FruitResponse> post(@RequestBody FruitResponse value) {
        return ResponseEntity.badRequest().build();
    }

}
