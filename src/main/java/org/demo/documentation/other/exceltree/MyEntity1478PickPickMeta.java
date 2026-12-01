package org.demo.documentation.other.exceltree;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@SuppressWarnings("EmptyMethod")
@Service
public class MyEntity1478PickPickMeta extends FieldMetaBuilder<MyEntity1478PickPickDTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyEntity1478PickPickDTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyEntity1478PickPickDTO_.customField);
		fields.setEnabled(MyEntity1478PickPickDTO_.customFieldNumber);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyEntity1478PickPickDTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.enableFilter(MyEntity1478PickPickDTO_.customField);
		fields.enableFilter(MyEntity1478PickPickDTO_.customFieldNumber);
		fields.enableFilter(MyEntity1478PickPickDTO_.parentId);
	}

}
