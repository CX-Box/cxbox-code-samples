package org.demo.documentation.additional.validationfailsonviewchange;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.DrillDownType;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.dto.rowmeta.PostAction;
import org.cxbox.core.service.action.Actions;
import org.springframework.stereotype.Service;

/**
 * The create button of the list view and the form of the creation (with a required field) work with the same BC.
 */
@RequiredArgsConstructor
@Service
public class MyExample6510Service extends VersionAwareResponseService<MyExample6510DTO, MyEntity6510> {

	private final MyEntity6510Repository repository;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample6510Meta> meta = MyExample6510Meta.class;

	@Override
	protected CreateResult<MyExample6510DTO> doCreateEntity(MyEntity6510 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity)).setAction(PostAction.drillDown(
				DrillDownType.INNER,
				"/screen/myexample6510/view/myexample6510form/" + CxboxMyExample6510Controller.myexample6510 + "/" + entity.getId()
		));
	}

	@Override
	protected ActionResultDTO<MyExample6510DTO> doUpdateEntity(MyEntity6510 entity, MyExample6510DTO data,
															 BusinessComponent bc) {
		if (data.isFieldChanged(MyExample6510DTO_.customField)) {
			entity.setCustomField(data.getCustomField());
		}
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	public Actions<MyExample6510DTO> getActions() {
		return Actions.<MyExample6510DTO>builder()
				.create(crt -> crt.text("Add"))
				.save(sv -> sv.text("Save"))
				.build();
	}

}
