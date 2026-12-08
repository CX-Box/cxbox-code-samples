package org.demo.documentation.feature.actions.custom;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.service.action.Actions;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MyExample6111DeleteLogService extends VersionAwareResponseService<MyExample6111DeleteLogDTO, MyEntity6111DeleteLog> {

	private final MyEntity6111DeleteLogRepository repository;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample6111DeleteLogMeta> meta = MyExample6111DeleteLogMeta.class;

	@Override
	protected CreateResult<MyExample6111DeleteLogDTO> doCreateEntity(MyEntity6111DeleteLog entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample6111DeleteLogDTO> doUpdateEntity(MyEntity6111DeleteLog entity, MyExample6111DeleteLogDTO data, BusinessComponent bc) {
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample6111DeleteLogDTO> getActions() {
		return Actions.<MyExample6111DeleteLogDTO>builder().build();
	}

}
