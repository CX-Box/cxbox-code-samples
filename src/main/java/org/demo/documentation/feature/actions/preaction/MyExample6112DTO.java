package org.demo.documentation.feature.actions.preaction;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;
import org.cxbox.core.util.filter.provider.impl.EnumValueProvider;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;

@Getter
@Setter
@NoArgsConstructor
public class MyExample6112DTO extends DataResponseDTO {

	private String name;

	@SearchParameter(name = "status", provider = EnumValueProvider.class)
	private StatusEnum status;

	public MyExample6112DTO(MyEntity6112 entity) {
		this.id = entity.getId().toString();
		this.name = entity.getName();
		this.status = entity.getStatus();
	}

}
