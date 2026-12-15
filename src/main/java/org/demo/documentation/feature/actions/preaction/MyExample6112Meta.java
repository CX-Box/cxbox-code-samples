package org.demo.documentation.feature.actions.preaction;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.stereotype.Service;

@Service
public class MyExample6112Meta extends FieldMetaBuilder<MyExample6112DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6112DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample6112DTO_.name);
		fields.setEnumValues(MyExample6112DTO_.status, StatusEnum.values());
		fields.setEnabled(MyExample6112DTO_.status);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6112DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.setEnumFilterValues(fields, MyExample6112DTO_.status, StatusEnum.values());
	}

}
