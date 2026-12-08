package cat.itacademy.s04.t02.n01.fruit_api_h2;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class BeanAnnotationValidator {
    private final Validator validator;

    public <T> void validate(T request) {
        Set<ConstraintViolation<T>> violations =
                validator.validate(request);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
