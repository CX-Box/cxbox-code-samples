package org.demo.documentation.other.exceltree;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample1478Meta extends FieldMetaBuilder<MyExample1478DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample1478DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample1478DTO_.customField);
		fields.setEnabled(MyExample1478DTO_.customFieldNumber);
		fields.setEnabled(MyExample1478DTO_.customFieldMultivalue);
		fields.setEnabled(MyExample1478DTO_.customFieldPicktree);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample1478DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.enableFilter(MyExample1478DTO_.customField);
		fields.enableFilter(MyExample1478DTO_.customFieldNumber);
		fields.enableFilter(MyExample1478DTO_.parentId);
	}

}
