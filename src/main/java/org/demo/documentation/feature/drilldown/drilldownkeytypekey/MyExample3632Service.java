package org.demo.documentation.feature.drilldown.drilldownkeytypekey;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.service.action.Actions;
import org.springframework.stereotype.Service;

@SuppressWarnings({"java:S1170", "EmptyMethod"})
@RequiredArgsConstructor
@Service
public class MyExample3632Service extends VersionAwareResponseService<MyExample3632DTO, MyEntity3632> {

	private final MyEntity3632Repository repository;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample3632Meta> meta = MyExample3632Meta.class;

	@Override
	protected CreateResult<MyExample3632DTO> doCreateEntity(MyEntity3632 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample3632DTO> doUpdateEntity(MyEntity3632 entity, MyExample3632DTO data,
			BusinessComponent bc) {
		if (data.isFieldChanged(MyExample3632DTO_.customField)) {
			entity.setCustomField(data.getCustomField());
		}
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample3632DTO> getActions() {
		return Actions.<MyExample3632DTO>builder()
				.save(sv -> sv.text("Save"))
				.build();
	}

}
