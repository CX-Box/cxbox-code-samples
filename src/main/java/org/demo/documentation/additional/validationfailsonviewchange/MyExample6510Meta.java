package org.demo.documentation.additional.validationfailsonviewchange;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample6510Meta extends FieldMetaBuilder<MyExample6510DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6510DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample6510DTO_.customField);
		fields.setRequired(MyExample6510DTO_.customField);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6510DTO> fields, InnerBcDescription bcDescription, Long parentId) {
	}

}
