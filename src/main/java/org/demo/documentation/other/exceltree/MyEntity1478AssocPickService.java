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
public class MyEntity1478AssocPickService extends VersionAwareResponseService<MyEntity1478AssocPickDTO, MyEntity1478Assoc> {

	@Getter(onMethod_ = @Override)
	private final Class<MyEntity1478AssocPickMeta> meta = MyEntity1478AssocPickMeta.class;

	@Override
	protected CreateResult<MyEntity1478AssocPickDTO> doCreateEntity(MyEntity1478Assoc entity, BusinessComponent bc) {
		return null;
	}

	@Override
	protected ActionResultDTO<MyEntity1478AssocPickDTO> doUpdateEntity(MyEntity1478Assoc entity, MyEntity1478AssocPickDTO data,
																	   BusinessComponent bc) {
		return null;
	}

}
