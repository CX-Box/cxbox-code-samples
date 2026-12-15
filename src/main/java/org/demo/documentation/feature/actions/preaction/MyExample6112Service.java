package org.demo.documentation.feature.actions.preaction;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.dto.rowmeta.PostAction;
import org.cxbox.core.dto.rowmeta.PreAction;
import org.cxbox.core.service.action.ActionScope;
import org.cxbox.core.service.action.Actions;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.stereotype.Service;

@SuppressWarnings("java:S1170")
@RequiredArgsConstructor
@Service
public class MyExample6112Service extends VersionAwareResponseService<MyExample6112DTO, MyEntity6112> {

	private final MyEntity6112Repository repository;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample6112Meta> meta = MyExample6112Meta.class;

	@Override
	protected CreateResult<MyExample6112DTO> doCreateEntity(MyEntity6112 entity, BusinessComponent bc) {
		entity.setStatus(StatusEnum.NEW);
		repository.save(entity);
		return new CreateResult<>(entityToDto(bc, entity));
	}

	@Override
	protected ActionResultDTO<MyExample6112DTO> doUpdateEntity(MyEntity6112 entity, MyExample6112DTO data, BusinessComponent bc) {
		if (data.isFieldChanged(MyExample6112DTO_.status)) {
			entity.setStatus(data.getStatus());
		}
		return new ActionResultDTO<>(entityToDto(bc, entity));
	}

	// --8<-- [start:getActions]
	@Override
	public Actions<MyExample6112DTO> getActions() {
		return Actions.<MyExample6112DTO>builder()
				// --8<-- [start:confirmRecord]
				.action(act -> act
						.action("approve", "Approve")
						.scope(ActionScope.RECORD)
						.withPreAction(PreAction.confirm(cf -> cf
								.title("Approve this request?")
								.text("The status will change to Approved.")
								.yesText("Approve")
								.noText("Not now")
						))
						.invoker((bc, dto) -> {
							MyEntity6112 entity = repository.findById(bc.getIdAsLong()).orElseThrow();
							entity.setStatus(StatusEnum.APPROVED);
							repository.save(entity);
							return new ActionResultDTO<>(entityToDto(bc, entity))
									.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112));
						})
				)
				// --8<-- [end:confirmRecord]
				// --8<-- [start:confirmBc]
				.action(act -> act
						.action("approveAll", "Approve all")
						.scope(ActionScope.BC)
						.withPreAction(PreAction.confirm(cf -> cf
								.title("Approve all requests?")
								.text("Every request will get the status Approved.")
								.yesText("Approve all")
								.noText("Not now")
						))
						.invoker((bc, dto) -> {
							repository.findAll().forEach(entity -> entity.setStatus(StatusEnum.APPROVED));
							return new ActionResultDTO<MyExample6112DTO>()
									.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112));
						})
				)
				// --8<-- [end:confirmBc]
				// --8<-- [start:infoRecord]
				.action(act -> act
						.action("notify", "Notify")
						.scope(ActionScope.RECORD)
						.withPreAction(PreAction.info("The assignee of this request is being notified"))
						.invoker((bc, dto) -> new ActionResultDTO<MyExample6112DTO>()
								.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112)))
				)
				// --8<-- [end:infoRecord]
				// --8<-- [start:infoBc]
				.action(act -> act
						.action("notifyAll", "Notify all")
						.scope(ActionScope.BC)
						.withPreAction(PreAction.info("Assignees of all requests are being notified, this can take a few seconds"))
						.invoker((bc, dto) -> new ActionResultDTO<MyExample6112DTO>()
								.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112)))
				)
				// --8<-- [end:infoBc]
				// --8<-- [start:errorRecord]
				.action(act -> act
						.action("remove", "Remove")
						.scope(ActionScope.RECORD)
						.withPreAction(PreAction.error("An approved request cannot be removed"))
						.invoker((bc, dto) -> {
							repository.deleteById(bc.getIdAsLong());
							return new ActionResultDTO<MyExample6112DTO>()
									.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112));
						})
				)
				// --8<-- [end:errorRecord]
				// --8<-- [start:errorBc]
				.action(act -> act
						.action("removeAll", "Remove all")
						.scope(ActionScope.BC)
						.withPreAction(PreAction.error("Requests cannot be removed while approved requests exist"))
						.invoker((bc, dto) -> {
							repository.deleteAll();
							return new ActionResultDTO<MyExample6112DTO>()
									.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112));
						})
				)
				// --8<-- [end:errorBc]
				// --8<-- [start:confirmWithWidgetRecord]
				.action(act -> act
						.action("review", "Review and approve")
						.scope(ActionScope.RECORD)
						.withPreAction(PreAction.confirmWithWidget("myexample6112formpopup", cfw -> cfw
								.title("Review the request before approving")
								.yesText("Approve")
								.noText("Cancel")
						))
						.invoker((bc, dto) -> {
							MyEntity6112 entity = repository.findById(bc.getIdAsLong()).orElseThrow();
							entity.setStatus(StatusEnum.APPROVED);
							repository.save(entity);
							return new ActionResultDTO<>(entityToDto(bc, entity))
									.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112));
						})
				)
				// --8<-- [end:confirmWithWidgetRecord]
				// --8<-- [start:confirmWithWidgetBc]
				.action(act -> act
						.action("reviewAll", "Review and approve all")
						.scope(ActionScope.BC)
						.withPreAction(PreAction.confirmWithWidget("myexample6112formpopup", cfw -> cfw
								.title("Review before approving all requests")
								.yesText("Approve all")
								.noText("Cancel")
						))
						.invoker((bc, dto) -> {
							repository.findAll().forEach(entity -> entity.setStatus(StatusEnum.APPROVED));
							return new ActionResultDTO<MyExample6112DTO>()
									.setAction(PostAction.refreshBc(PlatformMyExample6112Controller.myExampleBc6112));
						})
				)
				// --8<-- [end:confirmWithWidgetBc]
				.build();
	}
	// --8<-- [end:getActions]

}
