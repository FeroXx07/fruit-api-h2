package cat.itacademy.s04.t02.n01.fruit_api_h2.exception;

public class FruitNotFound extends RuntimeException {
    public FruitNotFound(String message) {
        super(message);
    }
}
