package org.demo.documentation.feature.drilldown.drilldownkeytypekey;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.DrillDownType;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample3632Meta extends FieldMetaBuilder<MyExample3632DTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample3632DTO> fields, InnerBcDescription bcDescription,
			Long id, Long parentId) {
		fields.setEnabled(MyExample3632DTO_.customField);
		// the link of the row meta: the field with "drillDown": false does not open it either
		fields.setDrilldown(
				MyExample3632DTO_.customField,
				DrillDownType.INNER,
				"/screen/myexample3632/view/myexample3632form/" + CxboxMyExample3632Controller.myexample3632 + "/" + id
		);
		String form = "#/screen/myexample3632/view/myexample3632form/" + CxboxMyExample3632Controller.myexample3632 + "/" + id;
		fields.setDrilldown(MyExample3632DTO_.withDrillDown, DrillDownType.RELATIVE_NEW, form);
		fields.setDrilldown(MyExample3632DTO_.withoutDrillDown, DrillDownType.RELATIVE_NEW, form);
	}

	// --8<-- [start:buildIndependentMeta]
	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample3632DTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.enableFilter(MyExample3632DTO_.customField);
		// the link comes from the record ("drillDownKey" of the widget field), the meta gives only the type,
		// the same for every record; the type from the record ("drillDownTypeKey") is above it
		fields.setDrilldown(MyExample3632DTO_.customFieldTypeKey, DrillDownType.INNER, null);
	}
	// --8<-- [end:buildIndependentMeta]

}
