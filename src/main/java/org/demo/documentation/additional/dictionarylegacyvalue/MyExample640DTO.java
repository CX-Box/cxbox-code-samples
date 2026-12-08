package org.demo.documentation.additional.dictionarylegacyvalue;

import java.util.Optional;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.model.core.entity.BaseEntity;

@Getter
@Setter
@NoArgsConstructor
public class MyExample640DTO extends DataResponseDTO {

	private String title;

	private DocumentType640 document;

	public MyExample640DTO(MyEntity640 entity) {
		this.id = Optional.of(entity).map(BaseEntity::getId).map(String::valueOf).orElse(null);
		this.title = entity.getTitle();
		this.document = entity.getDocument();
	}

}
