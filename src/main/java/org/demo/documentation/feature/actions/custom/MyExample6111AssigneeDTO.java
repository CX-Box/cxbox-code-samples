package org.demo.documentation.feature.actions.custom;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;

@Getter
@Setter
@NoArgsConstructor
public class MyExample6111AssigneeDTO extends DataResponseDTO {

	@SearchParameter(name = "name")
	private String name;

	public MyExample6111AssigneeDTO(MyEntity6111Assignee entity) {
		this.id = entity.getId().toString();
		this.name = entity.getName();
	}

}
