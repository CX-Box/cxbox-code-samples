package org.demo.documentation.feature.actions.custom;

import lombok.RequiredArgsConstructor;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MyExample6111AsyncService {

	private final MyEntity6111Repository repository;

	private final InternalAuthorizationService authzService;

	@Async
	public void approveAfterDelay(Long id) {
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		// a background thread has no security context of its own - authenticate as the system user before touching audited entities
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.findById(id).ifPresent(entity -> {
			entity.setStatus(StatusEnum.APPROVED);
			repository.save(entity);
		});
	}

}
