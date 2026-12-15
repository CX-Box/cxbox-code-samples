package org.demo.documentation.additional.notifications;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.api.service.session.IUser;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.crudma.impl.VersionAwareResponseService;
import org.cxbox.core.dto.rowmeta.ActionResultDTO;
import org.cxbox.core.dto.rowmeta.CreateResult;
import org.cxbox.core.service.action.ActionScope;
import org.cxbox.core.service.action.Actions;
import org.cxbox.core.util.session.SessionService;
import org.demo.conf.cxbox.extension.notification.Notification;
import org.demo.conf.cxbox.extension.notification.NotificationTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@SuppressWarnings("java:S1170")
public class MyExample1272Service extends VersionAwareResponseService<MyExample1272DTO, MyEntity1272> {

	/** More than one page of the window of the bell: the page holds 5 notifications */
	private static final int NOTIFICATIONS = 6;

	@Getter(onMethod_ = @Override)
	private final Class<MyExample1272Meta> meta = MyExample1272Meta.class;

	private final MyEntity1272Repository repository;

	private final NotificationTemplate notificationTemplate;

	private final SessionService sessionService;

	@Override
	protected CreateResult<MyExample1272DTO> doCreateEntity(MyEntity1272 entity, BusinessComponent bc) {
		return new CreateResult<>(entityToDto(bc, repository.save(entity)));
	}

	@Override
	protected ActionResultDTO<MyExample1272DTO> doUpdateEntity(MyEntity1272 entity, MyExample1272DTO data, BusinessComponent bc) {
		setIfChanged(data, MyExample1272DTO_.customField, entity::setCustomField);
		return new ActionResultDTO<>(entityToDto(bc, repository.save(entity)));
	}

	@Override
	public Actions<MyExample1272DTO> getActions() {
		return Actions.<MyExample1272DTO>builder()
				.save(sv -> sv.text("Save"))
				.action(act -> act
						.action("sendNotifications", "Send notifications")
						.scope(ActionScope.RECORD)
						.withAutoSaveBefore()
						.invoker((bc, dto) -> {
							IUser<Long> user = sessionService.getSessionUser();
							String text = repository.getReferenceById(bc.getIdAsLong()).getCustomField();
							for (int i = 1; i <= NOTIFICATIONS; i++) {
								notificationTemplate.saveAndSend(
										Notification.builder()
												.title("Notification")
												.text(text + " " + i + " of " + NOTIFICATIONS)
												.links(List.of())
												.time(ZonedDateTime.now(ZoneOffset.UTC))
												.build(),
										user
								);
							}
							return new ActionResultDTO<>(entityToDto(bc, repository.getReferenceById(bc.getIdAsLong())));
						})
				)
				.build();
	}

}
