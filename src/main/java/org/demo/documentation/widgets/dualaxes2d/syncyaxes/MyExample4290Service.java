package org.demo.documentation.widgets.dualaxes2d.syncyaxes;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.AnySourceVersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.springframework.stereotype.Service;

@SuppressWarnings({"java:S1170", "java:S2387"})
@RequiredArgsConstructor
@Service
public class MyExample4290Service extends AnySourceVersionAwareResponseService<MyExample4290DTO, MyExample4290DTO> {

	@Getter(onMethod_ = @Override)
	private final Class<MyExample4290Meta> meta = MyExample4290Meta.class;
	@Getter(onMethod_ = @Override)
	private final Class<MyExample4290Dao> dao = MyExample4290Dao.class;

	@Override
	protected CreateResult<MyExample4290DTO> doCreateEntity(MyExample4290DTO entity, BusinessComponent bc) {
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample4290DTO> doUpdateEntity(MyExample4290DTO entity, MyExample4290DTO data, BusinessComponent bc) {
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}
}
