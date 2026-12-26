package org.demo.documentation.fields.input.validationannotation;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample980Meta extends FieldMetaBuilder<MyExample980DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample980DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample980DTO_.customField);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample980DTO> fields, InnerBcDescription bcDescription,
									 Long parentId) {
		fields.enableFilter(MyExample980DTO_.customField);
	}

}