package org.demo.documentation.fields.multifield.filtrationenum;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.demo.documentation.fields.multifield.filtrationenum.enums.CustomField361RadioEnum;
import org.springframework.stereotype.Service;

@Service
public class MyExample361Meta extends FieldMetaBuilder<MyExample361DTO> {

	// --8<-- [start:buildRowDependentMeta]
	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample361DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnumValues(MyExample361DTO_.customFieldRadio, CustomField361RadioEnum.values());
		fields.setEnabled(MyExample361DTO_.customFieldRadio);
		fields.setEnabled(MyExample361DTO_.customFieldAdditional);
	}
	// --8<-- [end:buildRowDependentMeta]

	// --8<-- [start:buildIndependentMeta]
	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample361DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		// the key of the multifield column: its row meta defines the filter popup (filterable + the list of enum values)
		fields.enableFilter(MyExample361DTO_.customFieldRadioMultiField);
		fields.setEnumFilterValues(fields, MyExample361DTO_.customFieldRadioMultiField, CustomField361RadioEnum.values());
	}
	// --8<-- [end:buildIndependentMeta]

}
