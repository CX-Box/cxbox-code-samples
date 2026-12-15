package org.demo.documentation.additional.notifications;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MyEntity1272TestDataLoadService {

	private final MyEntity1272Repository repository;

	private final InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository.save(new MyEntity1272().setCustomField("Report is ready"));
	}

}
