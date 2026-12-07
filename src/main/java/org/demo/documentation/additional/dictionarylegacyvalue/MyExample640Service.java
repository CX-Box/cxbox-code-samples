package org.demo.documentation.additional.dictionarylegacyvalue;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.service.action.Actions;
import org.springframework.stereotype.Service;

@Service
@Getter
@RequiredArgsConstructor
public class MyExample640Service extends VersionAwareResponseService<MyExample640DTO, MyEntity640> {

	@Getter(onMethod_ = @Override)
	private final Class<MyExample640Meta> meta = MyExample640Meta.class;

	private final MyEntity640Repository repository;

	@Override
	protected CreateResult<MyExample640DTO> doCreateEntity(MyEntity640 entity, BusinessComponent bc) {
		return new CreateResult<>(entityToDto(bc, repository.save(entity)));
	}

	@Override
	protected ActionResultDTO<MyExample640DTO> doUpdateEntity(MyEntity640 entity, MyExample640DTO data, BusinessComponent bc) {
		setIfChanged(data, MyExample640DTO_.title, entity::setTitle);
		setIfChanged(data, MyExample640DTO_.document, entity::setDocument);
		return new ActionResultDTO<>(entityToDto(bc, repository.save(entity)));
	}

	@Override
	public Actions<MyExample640DTO> getActions() {
		return Actions.<MyExample640DTO>builder()
				.create(crt -> crt.text("Create"))
				.save(sv -> sv.text("Save"))
				.build();
	}

}
