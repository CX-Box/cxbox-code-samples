package org.demo.documentation.other.exceltree;

import java.util.Optional;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.dto.multivalue.MultivalueField;
import org.cxbox.core.util.filter.SearchParameter;
import org.cxbox.core.util.filter.provider.impl.BigDecimalValueProvider;
import org.cxbox.core.util.filter.provider.impl.LongValueProvider;

@Getter
@Setter
@NoArgsConstructor
public class MyExample1478DTO extends DataResponseDTO {

	@SearchParameter(name = "customField")
	private String customField;

	@SearchParameter(name = "customFieldNumber", provider = BigDecimalValueProvider.class)
	private Long customFieldNumber;

	/** The Tree tab. */
	@SearchParameter(name = "parentId", provider = LongValueProvider.class)
	private Long parentId;

	private Boolean isLeaf;

	@SearchParameter(name = "customFieldMultivalueList.id", provider = LongValueProvider.class)
	private MultivalueField customFieldMultivalue;

	private String customFieldMultivalueDisplayedKey;

	@SearchParameter(name = "customFieldPicktreeEntity.customField")
	private String customFieldPicktree;

	@SearchParameter(name = "customFieldPicktreeEntity.id", provider = LongValueProvider.class)
	private Long customFieldPicktreeId;

	public MyExample1478DTO(MyEntity1478 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
		this.customFieldNumber = entity.getCustomFieldNumber();
		this.parentId = entity.getParentId();
		this.isLeaf = entity.getChildren().isEmpty();
		this.customFieldMultivalue = entity.getCustomFieldMultivalueList().stream().collect(MultivalueField.toMultivalueField(
				e -> String.valueOf(e.getId()),
				e -> String.valueOf(e.getCustomField())
		));
		this.customFieldMultivalueDisplayedKey = StringUtils.abbreviate(entity.getCustomFieldMultivalueList().stream()
				.map(MyEntity1478Assoc::getCustomField)
				.map(String::valueOf)
				.collect(Collectors.joining(",")), 30);
		this.customFieldPicktree = Optional.ofNullable(entity.getCustomFieldPicktreeEntity())
				.map(MyEntity1478Pick::getCustomField)
				.orElse(null);
		this.customFieldPicktreeId = Optional.ofNullable(entity.getCustomFieldPicktreeEntity())
				.map(MyEntity1478Pick::getId)
				.orElse(null);
	}

}
