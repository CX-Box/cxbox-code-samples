package org.demo.documentation.widgets.property.filtration.filtergroup.forpicklist;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;
import org.cxbox.core.util.filter.provider.impl.LongValueProvider;


@Getter
@Setter
@NoArgsConstructor
public class MyEntity3630PickDTO extends DataResponseDTO {

	@SearchParameter(name = "customField")
	private String customField;

	/** The PickTreePopup tab. */
	@SearchParameter(name = "parentId", provider = LongValueProvider.class)
	private Long parentId;

	private Boolean isLeaf;

	public MyEntity3630PickDTO(MyEntity3630 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
		this.parentId = entity.getParentId();
		this.isLeaf = entity.getChildren().isEmpty();
	}

}
