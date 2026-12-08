package org.demo.documentation.feature.actions.custom;

import org.cxbox.core.crudma.bc.impl.InnerBcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.FieldMetaBuilder;
import org.springframework.stereotype.Service;

@Service
public class MyExample6111DeleteLogMeta extends FieldMetaBuilder<MyExample6111DeleteLogDTO> {

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample6111DeleteLogDTO> fields, InnerBcDescription bcDescription,
									  Long id, Long parentId) {
	}

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample6111DeleteLogDTO> fields, InnerBcDescription bcDescription, Long parentId) {
	}

}
