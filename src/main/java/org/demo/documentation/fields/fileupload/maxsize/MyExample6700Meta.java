package org.demo.documentation.fields.fileupload.maxsize;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;


@Service
public class MyExample6700Meta extends FieldMetaBuilder<MyExample6700DTO> {

	// --8<-- [start:buildRowDependentMeta]
	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6700DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample6700DTO_.customFieldId);
		fields.setEnabled(MyExample6700DTO_.customField);
		fields.setPlaceholder(MyExample6700DTO_.customField, "Max file size is 500 bytes");

	}
	// --8<-- [end:buildRowDependentMeta]

	// --8<-- [start:buildIndependentMeta]
	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6700DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.enableFilter(MyExample6700DTO_.customField);
		fields.setFileMaxSize(MyExample6700DTO_.customField, 500L);

	}
	// --8<-- [end:buildIndependentMeta]
}