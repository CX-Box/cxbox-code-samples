package org.demo.documentation.fields.multifield.filtrationenum;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.springframework.stereotype.Service;


@SuppressWarnings("java:S1170")
@RequiredArgsConstructor
@Service
public class MyExample361Service extends VersionAwareResponseService<MyExample361DTO, MyEntity361> {

	private final MyEntity361Repository repository;
	@Getter(onMethod_ = @Override)
	private final Class<MyExample361Meta> meta = MyExample361Meta.class;

	@Override
	protected CreateResult<MyExample361DTO> doCreateEntity(MyEntity361 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample361DTO> doUpdateEntity(MyEntity361 entity, MyExample361DTO data, BusinessComponent bc) {
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

}
