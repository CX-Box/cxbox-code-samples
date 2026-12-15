package org.demo.documentation.additional.notifications;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;

@Getter
@Setter
@NoArgsConstructor
public class MyExample1272DTO extends DataResponseDTO {

	private String customField;

	public MyExample1272DTO(MyEntity1272 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
	}

}
