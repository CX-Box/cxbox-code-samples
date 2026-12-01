package org.demo.documentation.widgets.property.filtration.filtergroupsave.forpicklist;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.demo.documentation.widgets.property.filtration.filtergroupsave.enums.CustomFieldDictionaryEnum;
import org.springframework.stereotype.Service;

@SuppressWarnings("EmptyMethod")
@Service
public class MyEntity3618PickPickMeta extends FieldMetaBuilder<MyEntity3618PickPickDTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyEntity3618PickPickDTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyEntity3618PickPickDTO_.customField);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyEntity3618PickPickDTO> fields, InnerBcDescription bcDescription,
									 Long parentId) {
		fields.setEnumFilterValues(fields, MyEntity3618PickPickDTO_.customFieldDictionary, CustomFieldDictionaryEnum.values());
		fields.enableFilter(MyEntity3618PickPickDTO_.customFieldDictionary);
		fields.enableFilter(MyEntity3618PickPickDTO_.customField);
		fields.enableFilter(MyEntity3618PickPickDTO_.parentId);
	}

}
