package org.demo.documentation.fields.fileupload.maxsize;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;

@Getter
@Setter
@NoArgsConstructor
public class MyExample6700DTO extends DataResponseDTO {


	@SearchParameter(name = "customField")
	private String customField;

	private String customFieldId;

	public MyExample6700DTO(MyEntity6700 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
		this.customFieldId = entity.getCustomFieldId();
	}
}
