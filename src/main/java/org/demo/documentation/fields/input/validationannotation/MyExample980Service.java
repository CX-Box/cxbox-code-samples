package org.demo.documentation.fields.input.validationannotation;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.service.action.Actions;
import org.springframework.stereotype.Service;

@SuppressWarnings("java:S1170")
@RequiredArgsConstructor
@Service
public class MyExample980Service extends VersionAwareResponseService<MyExample980DTO, MyEntity980> {

	private final MyEntity980Repository repository;
	@Getter(onMethod_ = @Override)
	private final Class<MyExample980Meta> meta = MyExample980Meta.class;

	@Override
	protected CreateResult<MyExample980DTO> doCreateEntity(MyEntity980 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample980DTO> doUpdateEntity(MyEntity980 entity, MyExample980DTO data,
															  BusinessComponent bc) {
		if (data.isFieldChanged(MyExample980DTO_.customField)) {
			entity.setCustomField(data.getCustomField());
		}

		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample980DTO> getActions() {
		return Actions.<MyExample980DTO>builder()
				.save(sv -> sv.text("Save"))
				.build();
	}

}