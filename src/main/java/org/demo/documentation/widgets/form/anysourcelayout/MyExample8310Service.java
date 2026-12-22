package org.demo.documentation.widgets.form.anysourcelayout;

import lombok.Getter;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.AnySourceVersionAwareResponseService;
import org.cxbox.core.dto.BusinessError;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.exception.BusinessException;
import org.cxbox.core.service.action.Actions;
import org.demo.repository.metabuilder.buildrowdependentmeta.isfieldchangenow.anysource.MyEntity3420Dao;
import org.demo.repository.metabuilder.buildrowdependentmeta.isfieldchangenow.anysource.MyEntity3420OutServiceDTO;
import org.demo.repository.metabuilder.buildrowdependentmeta.isfieldchangenow.anysource.MyExample3420DTO;
import org.demo.repository.metabuilder.buildrowdependentmeta.isfieldchangenow.anysource.MyExample3420DTO_;
import org.springframework.stereotype.Service;

@Service
public class MyExample8310Service extends AnySourceVersionAwareResponseService<MyExample3420DTO, MyEntity3420OutServiceDTO> {

	@Getter(onMethod_ = @Override)
	private final Class<MyExample8310Meta> meta = MyExample8310Meta.class;

	@Getter(onMethod_ = @Override)
	private final Class<MyEntity3420Dao> dao = MyEntity3420Dao.class;

	@Override
	protected CreateResult<MyExample3420DTO> doCreateEntity(MyEntity3420OutServiceDTO entity, BusinessComponent bc) {
		entity.setCustomField("New customer");
		entity.setCustomFieldNew("London");
		entity.setProduct("New product");
		updateSummaries(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample3420DTO> doPreview(
			MyEntity3420OutServiceDTO entity, MyExample3420DTO data, BusinessComponent bc) {
		applyFormValues(entity, data);
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample3420DTO> doUpdateEntity(
			MyEntity3420OutServiceDTO entity, MyExample3420DTO data, BusinessComponent bc) {
		applyFormValues(entity, data);

		var errors = new BusinessError.Entity(bc);
		if (entity.getCustomField() == null || entity.getCustomField().strip().length() < 3) {
			errors.addField(MyExample3420DTO_.customField.getName(), "Customer must contain at least three characters.");
		}
		if (entity.getProduct() == null || entity.getProduct().strip().length() < 3) {
			errors.addField(MyExample3420DTO_.product.getName(), "Product must contain at least three characters.");
		}
		if (!errors.getFields().isEmpty()) {
			throw new BusinessException().setEntity(errors);
		}

		updateSummaries(entity);
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	private void applyFormValues(MyEntity3420OutServiceDTO entity, MyExample3420DTO data) {
		setIfChanged(data, MyExample3420DTO_.customField, entity::setCustomField);
		setIfChanged(data, MyExample3420DTO_.customFieldNew, city -> entity.setCustomFieldNew(city == null ? "" : city));
		setIfChanged(data, MyExample3420DTO_.product, entity::setProduct);
	}

	private void updateSummaries(MyEntity3420OutServiceDTO entity) {
		var city = entity.getCustomFieldNew() == null ? "" : entity.getCustomFieldNew();
		entity.setStreet(MyExample8310Meta.shipmentLabel(entity.getCustomField(), city));
		entity.setDescriptionProduct(MyExample8310Meta.productSummary(entity.getProduct()));
	}

	@Override
	public Actions<MyExample3420DTO> getActions() {
		return Actions.<MyExample3420DTO>builder()
				.create(action -> action.text("Add"))
				.cancelCreate(action -> action.text("Cancel"))
				.save(action -> action.text("Save"))
				.delete(action -> action.text("Delete"))
				.build();
	}
}
