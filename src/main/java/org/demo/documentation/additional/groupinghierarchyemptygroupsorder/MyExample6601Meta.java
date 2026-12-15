package org.demo.documentation.additional.groupinghierarchyemptygroupsorder;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.demo.documentation.additional.groupinghierarchyemptygroupsorder.enums.CustomFieldDictionaryEnum;
import org.demo.documentation.additional.groupinghierarchyemptygroupsorder.enums.CustomFieldDictionaryLevelTwoEnum;
import org.springframework.stereotype.Service;

@SuppressWarnings("EmptyMethod")
@Service
public class MyExample6601Meta extends FieldMetaBuilder<MyExample6601DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6601DTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnumValues(MyExample6601DTO_.customFieldDictionaryLevelTwo, CustomFieldDictionaryLevelTwoEnum.values());
		fields.setEnabled(MyExample6601DTO_.customFieldDictionaryLevelTwo);
		fields.setEnumValues(MyExample6601DTO_.customFieldDictionary, CustomFieldDictionaryEnum.values());
		fields.setEnabled(MyExample6601DTO_.customFieldDictionary);
		fields.setEnabled(MyExample6601DTO_.customField);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6601DTO> fields, InnerBcDescription bcDescription,
									 Long parentId) {
		fields.setEnumFilterValues(
				fields,
				MyExample6601DTO_.customFieldDictionaryLevelTwo,
				CustomFieldDictionaryLevelTwoEnum.values()
		);
		fields.enableFilter(MyExample6601DTO_.customFieldDictionaryLevelTwo);
		fields.setEnumFilterValues(fields, MyExample6601DTO_.customFieldDictionary, CustomFieldDictionaryEnum.values());
		fields.enableFilter(MyExample6601DTO_.customFieldDictionary);
		fields.defaultGroupingHierarchy(
				MyExample6601DTO_.customFieldDictionary,
				MyExample6601DTO_.customFieldDictionaryLevelTwo,
				// the order of the groups is not alphabetical: Middle goes before High on both levels
				lvl -> lvl
						.add(CustomFieldDictionaryEnum.LEVEL_1_MIDDLE)
						.add(
								CustomFieldDictionaryEnum.LEVEL_1_HIGH,
								lvl2 -> lvl2
										.add(CustomFieldDictionaryLevelTwoEnum.LEVEL_2_MIDDLE)
										.add(CustomFieldDictionaryLevelTwoEnum.LEVEL_2_HIGH)
						)
		);
	}
}