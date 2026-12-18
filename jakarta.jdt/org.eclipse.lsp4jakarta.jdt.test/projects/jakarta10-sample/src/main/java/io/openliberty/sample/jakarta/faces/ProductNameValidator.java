package io.openliberty.sample.jakarta.faces;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

/**
 * Sample JSF Validator using:
 *  - Jakarta Faces 4.0 (EE 10)
 */
@FacesValidator("productNameValidator")
public class ProductNameValidator implements Validator<String> {

    private static final int MAX_LENGTH = 100;

    @Override
    public void validate(FacesContext context, UIComponent component, String value)
            throws ValidatorException {
        if (value == null || value.isBlank()) {
            throw new ValidatorException(
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Name is required", null));
        }
        if (value.length() > MAX_LENGTH) {
            throw new ValidatorException(
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Name must not exceed " + MAX_LENGTH + " characters", null));
        }
    }
}
