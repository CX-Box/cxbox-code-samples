package org.demo.documentation.additional.validationfailsonviewchange;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;

@Getter
@Setter
@NoArgsConstructor
public class MyExample6510DTO extends DataResponseDTO {

	@SearchParameter(name = "customField")
	private String customField;

	public MyExample6510DTO(MyEntity6510 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
	}

}
