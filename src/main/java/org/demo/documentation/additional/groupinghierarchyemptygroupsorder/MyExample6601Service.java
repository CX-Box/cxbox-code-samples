package org.demo.documentation.additional.groupinghierarchyemptygroupsorder;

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
public class MyExample6601Service extends VersionAwareResponseService<MyExample6601DTO, MyEntity6601> {

	private final MyEntity6601Repository repository;
	@Getter(onMethod_ = @Override)
	private final Class<MyExample6601Meta> meta = MyExample6601Meta.class;

	@Override
	protected CreateResult<MyExample6601DTO> doCreateEntity(MyEntity6601 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample6601DTO> doUpdateEntity(MyEntity6601 entity, MyExample6601DTO data, BusinessComponent bc) {
		setIfChanged(data, MyExample6601DTO_.customFieldDictionaryLevelTwo, entity::setCustomFieldDictionaryLevelTwo);
		setIfChanged(data, MyExample6601DTO_.customFieldDictionary, entity::setCustomFieldDictionary);
		if (data.isFieldChanged(MyExample6601DTO_.customField)) {
			entity.setCustomField(data.getCustomField());
		}
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample6601DTO> getActions() {
		return Actions.<MyExample6601DTO>builder()
				.create(crt -> crt.text("Add"))
				.save(sv -> sv.text("Save"))
				.cancelCreate(ccr -> ccr.text("Cancel").available(bc -> true))
				.delete(dlt -> dlt.text("Delete"))
				.build();
	}


}

