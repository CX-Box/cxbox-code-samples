package org.demo.documentation.feature.actions.custom;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.stereotype.Service;

@Service
public class MyExample6111Meta extends FieldMetaBuilder<MyExample6111DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6111DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample6111DTO_.name);
		fields.setEnumValues(MyExample6111DTO_.status, StatusEnum.values());
		fields.setEnabled(MyExample6111DTO_.status);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6111DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.setEnumFilterValues(fields, MyExample6111DTO_.status, StatusEnum.values());
	}

}
