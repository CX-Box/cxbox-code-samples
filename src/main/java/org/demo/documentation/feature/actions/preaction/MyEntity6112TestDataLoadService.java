package org.demo.documentation.feature.actions.preaction;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyEntity6112TestDataLoadService {

	@Autowired
	MyEntity6112Repository repository;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository.save(new MyEntity6112().setName("Request #1").setStatus(StatusEnum.NEW));
		repository.save(new MyEntity6112().setName("Request #2").setStatus(StatusEnum.NEW));
		repository.save(new MyEntity6112().setName("Request #3").setStatus(StatusEnum.APPROVED));
	}

}
