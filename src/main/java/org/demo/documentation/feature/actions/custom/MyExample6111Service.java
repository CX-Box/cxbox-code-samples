package org.demo.documentation.feature.actions.custom;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.api.data.dto.MassDTO;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.MessageType;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.dto.rowmeta.MassActionResultDTO;
import org.cxbox.core.dto.rowmeta.PostAction;
import org.cxbox.core.dto.rowmeta.PreAction;
import org.cxbox.core.service.action.ActionScope;
import org.cxbox.core.service.action.Actions;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("java:S1170")
@RequiredArgsConstructor
@Service
public class MyExample6111Service extends VersionAwareResponseService<MyExample6111DTO, MyEntity6111> {

	private final MyEntity6111Repository repository;
	@Getter(onMethod_ = @Override)
	private final Class<MyExample6111Meta> meta = MyExample6111Meta.class;

	@Override
	protected CreateResult<MyExample6111DTO> doCreateEntity(MyEntity6111 entity, BusinessComponent bc) {
		entity.setStatus(StatusEnum.NEW);
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample6111DTO> doUpdateEntity(MyEntity6111 entity, MyExample6111DTO data, BusinessComponent bc) {
		if (data.isFieldChanged(MyExample6111DTO_.status)) {
			entity.setStatus(data.getStatus());
		}
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	// --8<-- [start:getActions]
	@Override
	public Actions<MyExample6111DTO> getActions() {
		return Actions.<MyExample6111DTO>builder()
				.create(crt -> crt.text("Add"))
				.save(sv -> sv.text("Save"))
				.cancelCreate(ccr -> ccr.text("Cancel").available(bc -> true))
				.delete(dlt -> dlt.text("Delete"))
				// --8<-- [start:approve]
				.action(act -> act
						.action("approve", "Approve")
						.scope(ActionScope.RECORD)
						.withPreAction(PreAction.confirm(cf -> cf.text("Approve this request?")))
						.invoker((bc, dto) -> {
							MyEntity6111 entity = repository.findById(bc.getIdAsLong()).orElseThrow();
							entity.setStatus(StatusEnum.APPROVED);
							repository.save(entity);
							return new ActionResultDTO<>(entityToDto(bc, entity))
									.setAction(PostAction.refreshBc(PlatformMyExample6111Controller.myExampleBc6111));
						})
				)
				// --8<-- [end:approve]
				// --8<-- [start:approveAll]
				.action(act -> act
						.action("approveAll", "Approve all")
						.scope(ActionScope.BC)
						.withPreAction(PreAction.info("Approving every pending request, this can take a few seconds"))
						.invoker((bc, dto) -> {
							repository.findAll().forEach(entity -> entity.setStatus(StatusEnum.APPROVED));
							return new ActionResultDTO<MyExample6111DTO>()
									.setAction(PostAction.refreshBc(PlatformMyExample6111Controller.myExampleBc6111));
						})
				)
				// --8<-- [end:approveAll]
				// --8<-- [start:approveSelected]
				.action(act -> act
						.action("approveSelected", "Approve selected")
						.scope(ActionScope.MASS)
						.withPreAction(PreAction.confirmWithWidget("myexample6111formpopup", cfw -> cfw
								.title("Approve the selected requests?")
								.yesText("Approve")
								.noText("Cancel")
						))
						.massInvoker((bc, data, ids) -> {
							Set<MassDTO> massResult = ids.stream()
									.map(id -> {
										try {
											MyEntity6111 entity = repository.findById(Long.parseLong(id)).orElseThrow();
											entity.setStatus(StatusEnum.APPROVED);
											repository.save(entity);
											return MassDTO.success(id);
										} catch (Exception e) {
											return MassDTO.fail(id, "cannot approve");
										}
									})
									.collect(Collectors.toSet());
							return new MassActionResultDTO<MyExample6111DTO>(massResult)
									.setAction(PostAction.showMessage(MessageType.INFO, "The selected requests were approved!"));
						})
				)
				// --8<-- [end:approveSelected]
				// --8<-- [start:removeApproved]
				.action(act -> act
						.action("removeApproved", "Remove")
						.scope(ActionScope.RECORD)
						.withPreAction(PreAction.error("Approved requests cannot be removed"))
						.invoker((bc, dto) -> {
							repository.deleteById(bc.getIdAsLong());
							return new ActionResultDTO<MyExample6111DTO>()
									.setAction(PostAction.refreshBc(PlatformMyExample6111Controller.myExampleBc6111));
						})
				)
				// --8<-- [end:removeApproved]
				.build();
	}
	// --8<-- [end:getActions]

}
