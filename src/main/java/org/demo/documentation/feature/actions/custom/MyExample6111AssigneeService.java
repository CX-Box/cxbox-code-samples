package org.demo.documentation.feature.actions.custom;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MyExample6111AssigneeService extends VersionAwareResponseService<MyExample6111AssigneeDTO, MyEntity6111Assignee> {

	@Getter(onMethod_ = @Override)
	private final Class<MyExample6111AssigneeMeta> meta = MyExample6111AssigneeMeta.class;

	@Override
	protected CreateResult<MyExample6111AssigneeDTO> doCreateEntity(MyEntity6111Assignee entity, BusinessComponent bc) {
		return null;
	}

	@Override
	protected ActionResultDTO<MyExample6111AssigneeDTO> doUpdateEntity(MyEntity6111Assignee entity, MyExample6111AssigneeDTO data, BusinessComponent bc) {
		return null;
	}

}
