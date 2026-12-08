package org.demo.documentation.feature.actions.custom;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample6111AssigneeMeta extends FieldMetaBuilder<MyExample6111AssigneeDTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6111AssigneeDTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
		fields.setEnabled(MyExample6111AssigneeDTO_.name);
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6111AssigneeDTO> fields, InnerBcDescription bcDescription, Long parentId) {
		fields.enableFilter(MyExample6111AssigneeDTO_.name);
	}

}
