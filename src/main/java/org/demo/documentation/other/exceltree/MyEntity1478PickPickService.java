package org.demo.documentation.other.exceltree;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.springframework.stereotype.Service;

@SuppressWarnings("java:S1170")
@RequiredArgsConstructor
@Getter
@Service
public class MyEntity1478PickPickService extends VersionAwareResponseService<MyEntity1478PickPickDTO, MyEntity1478Pick> {

	@Getter(onMethod_ = @Override)
	private final Class<MyEntity1478PickPickMeta> meta = MyEntity1478PickPickMeta.class;

	@Override
	protected CreateResult<MyEntity1478PickPickDTO> doCreateEntity(MyEntity1478Pick entity, BusinessComponent bc) {
		return null;
	}

	@Override
	protected ActionResultDTO<MyEntity1478PickPickDTO> doUpdateEntity(MyEntity1478Pick entity, MyEntity1478PickPickDTO data,
																	  BusinessComponent bc) {
		return null;
	}

}
