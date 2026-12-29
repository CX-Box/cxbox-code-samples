package org.demo.documentation.additional.dictionarylegacyvalue;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample640Meta extends FieldMetaBuilder<MyExample640DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample640DTO> fields, InnerBcDescription bcDescription,
			Long id, Long parentId) {
		fields.setEnabled(MyExample640DTO_.title, MyExample640DTO_.document);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample640DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		// icons are known for all the values, including REFERENCE
		fields.setEnumIcons(MyExample640DTO_.document, DocumentType640.iconMap());
		// REFERENCE is excluded from the dictionary: it is not in the values of the field meta
		fields.setEnumValues(MyExample640DTO_.document, DocumentType640.POLICY, DocumentType640.TECHNICAL, DocumentType640.LEGAL);
	}

}
