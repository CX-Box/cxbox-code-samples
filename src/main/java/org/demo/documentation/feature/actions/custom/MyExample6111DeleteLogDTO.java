package org.demo.documentation.feature.actions.custom;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;

@Getter
@Setter
@NoArgsConstructor
public class MyExample6111DeleteLogDTO extends DataResponseDTO {

	private String deletedRecordName;

	public MyExample6111DeleteLogDTO(MyEntity6111DeleteLog entity) {
		this.id = entity.getId().toString();
		this.deletedRecordName = entity.getDeletedRecordName();
	}

}
