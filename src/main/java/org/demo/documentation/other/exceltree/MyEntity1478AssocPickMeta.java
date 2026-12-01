package org.demo.documentation.other.exceltree;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@SuppressWarnings("EmptyMethod")
@Service
public class MyEntity1478AssocPickMeta extends FieldMetaBuilder<MyEntity1478AssocPickDTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyEntity1478AssocPickDTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyEntity1478AssocPickDTO_.customField);
		fields.setEnabled(MyEntity1478AssocPickDTO_.customFieldNumber);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyEntity1478AssocPickDTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.enableFilter(MyEntity1478AssocPickDTO_.customField);
		fields.enableFilter(MyEntity1478AssocPickDTO_.customFieldNumber);
		fields.enableFilter(MyEntity1478AssocPickDTO_.parentId);
	}

}
