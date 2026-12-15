package org.demo.documentation.additional.notifications;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample1272Meta extends FieldMetaBuilder<MyExample1272DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample1272DTO> fields, InnerBcDescription bcDescription,
			Long id, Long parentId) {
		fields.setEnabled(MyExample1272DTO_.customField);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample1272DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		// no independent meta
	}

}
