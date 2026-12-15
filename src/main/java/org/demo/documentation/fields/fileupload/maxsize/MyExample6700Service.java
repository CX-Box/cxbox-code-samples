package org.demo.documentation.fields.fileupload.maxsize;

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
public class MyExample6700Service extends VersionAwareResponseService<MyExample6700DTO, MyEntity6700> {

	private final MyEntity6700Repository repository;
	@Getter(onMethod_ = @Override)
	private final Class<MyExample6700Meta> meta = MyExample6700Meta.class;

	@Override
	protected CreateResult<MyExample6700DTO> doCreateEntity(MyEntity6700 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample6700DTO> doUpdateEntity(MyEntity6700 entity, MyExample6700DTO data, BusinessComponent bc) {
		setIfChanged(data, MyExample6700DTO_.customFieldId, entity::setCustomFieldId);
		setIfChanged(data, MyExample6700DTO_.customField, entity::setCustomField);

		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample6700DTO> getActions() {
		return Actions.<MyExample6700DTO>builder()
				.create(crt -> crt.text("Add"))
				.save(sv -> sv.text("Save"))
				.cancelCreate(ccr -> ccr.text("Cancel").available(bc -> true))
				.delete(dlt -> dlt.text("Delete"))
				.build();
	}

}