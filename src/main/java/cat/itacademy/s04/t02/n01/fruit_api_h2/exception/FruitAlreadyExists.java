package cat.itacademy.s04.t02.n01.fruit_api_h2.exception;

public class FruitAlreadyExists extends RuntimeException {
    public FruitAlreadyExists(String message) {
        super(message);
    }
}
