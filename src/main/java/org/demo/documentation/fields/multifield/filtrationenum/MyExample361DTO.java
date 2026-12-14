package org.demo.documentation.fields.multifield.filtrationenum;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;
import org.cxbox.core.util.filter.provider.impl.EnumValueProvider;
import org.demo.documentation.fields.multifield.filtrationenum.enums.CustomField361RadioEnum;


@Getter
@Setter
@NoArgsConstructor
public class MyExample361DTO extends DataResponseDTO {

	// --8<-- [start:searchParameter]
	@SearchParameter(name = "customFieldRadio", provider = EnumValueProvider.class)
	private CustomField361RadioEnum customFieldRadio;
	@SearchParameter(name = "customFieldRadio", provider = EnumValueProvider.class)
	private CustomField361RadioEnum customFieldRadioMultiField;
	// --8<-- [end:searchParameter]
	private String customFieldAdditional;

	public MyExample361DTO(MyEntity361 entity) {
		this.id = entity.getId().toString();
		this.customFieldRadio = entity.getCustomFieldRadio();
		this.customFieldRadioMultiField = entity.getCustomFieldRadio();
		this.customFieldAdditional = entity.getCustomFieldAdditional();
	}
}
