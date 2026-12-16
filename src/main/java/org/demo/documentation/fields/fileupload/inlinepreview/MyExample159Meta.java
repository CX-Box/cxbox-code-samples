package org.demo.documentation.fields.fileupload.inlinepreview;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample159Meta extends FieldMetaBuilder<MyExample159DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample159DTO> fields, InnerBcDescription bcDescription,
			Long id, Long parentId) {
		fields.setEnabled(MyExample159DTO_.document);
		fields.setEnabled(MyExample159DTO_.documentId);
		fields.setEnabled(MyExample159DTO_.image);
		fields.setEnabled(MyExample159DTO_.imageId);
		fields.setEnabled(MyExample159DTO_.emptyDocument);
		fields.setEnabled(MyExample159DTO_.emptyDocumentId);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample159DTO> fields, InnerBcDescription bcDescription, Long parentId) {
	}

}
