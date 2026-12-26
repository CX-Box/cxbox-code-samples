package org.demo.documentation.fields.input.validationannotation;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;

@Getter
@Setter
@NoArgsConstructor
public class MyExample980DTO extends DataResponseDTO {

	// CXBOX-980: a validation message with manual line breaks (\n). The front renders the field error text
	// with white-space: pre-line (Form help and the list cell tooltip), so each \n starts a new line instead
	// of the message collapsing into one paragraph
	public static final String VALIDATION_MESSAGE = "The field can contain only letters.\n"
			+ "Digits, spaces and special characters are not allowed.\n"
			+ "Please correct the value and save the record again.";

	@SearchParameter(name = "customField")
	@Pattern(regexp = "[A-Za-z]+", message = VALIDATION_MESSAGE)
	private String customField;

	public MyExample980DTO(MyEntity980 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
	}

}