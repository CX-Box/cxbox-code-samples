package org.demo.documentation.fields.fileupload.inlinepreview;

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
public class MyExample159Service extends VersionAwareResponseService<MyExample159DTO, MyEntity159> {

	private final MyEntity159Repository repository;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample159Meta> meta = MyExample159Meta.class;

	@Override
	protected CreateResult<MyExample159DTO> doCreateEntity(MyEntity159 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample159DTO> doUpdateEntity(MyEntity159 entity, MyExample159DTO data, BusinessComponent bc) {
		setIfChanged(data, MyExample159DTO_.document, entity::setDocument);
		setIfChanged(data, MyExample159DTO_.documentId, entity::setDocumentId);
		setIfChanged(data, MyExample159DTO_.image, entity::setImage);
		setIfChanged(data, MyExample159DTO_.imageId, entity::setImageId);
		setIfChanged(data, MyExample159DTO_.emptyDocument, entity::setEmptyDocument);
		setIfChanged(data, MyExample159DTO_.emptyDocumentId, entity::setEmptyDocumentId);
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample159DTO> getActions() {
		return Actions.<MyExample159DTO>builder()
				.save(sv -> sv.text("Save"))
				.build();
	}

}
