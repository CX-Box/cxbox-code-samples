package org.demo.documentation.other.exceltree;

import java.util.Objects;
import jakarta.persistence.EntityManager;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.dto.multivalue.MultivalueFieldSingleValue;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@SuppressWarnings("java:S1170")
@RequiredArgsConstructor
@Service
public class MyExample1478Service extends VersionAwareResponseService<MyExample1478DTO, MyEntity1478> {

	private final MyEntity1478Repository repository;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample1478Meta> meta = MyExample1478Meta.class;

	@Autowired
	private EntityManager entityManager;

	@Override
	protected CreateResult<MyExample1478DTO> doCreateEntity(MyEntity1478 entity, BusinessComponent bc) {
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample1478DTO> doUpdateEntity(MyEntity1478 entity, MyExample1478DTO data, BusinessComponent bc) {
		if (data.isFieldChanged(MyExample1478DTO_.customFieldMultivalue)) {
			entity.getCustomFieldMultivalueList().clear();
			entity.getCustomFieldMultivalueList().addAll(data.getCustomFieldMultivalue().getValues().stream()
					.map(MultivalueFieldSingleValue::getId)
					.filter(Objects::nonNull)
					.map(Long::parseLong)
					.map(e -> entityManager.getReference(MyEntity1478Assoc.class, e))
					.toList());
		}
		if (data.isFieldChanged(MyExample1478DTO_.customFieldPicktreeId)) {
			entity.setCustomFieldPicktreeEntity(data.getCustomFieldPicktreeId() != null
					? entityManager.getReference(MyEntity1478Pick.class, data.getCustomFieldPicktreeId())
					: null);
		}
		setIfChanged(data, MyExample1478DTO_.customField, entity::setCustomField);
		setIfChanged(data, MyExample1478DTO_.customFieldNumber, entity::setCustomFieldNumber);
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

}
