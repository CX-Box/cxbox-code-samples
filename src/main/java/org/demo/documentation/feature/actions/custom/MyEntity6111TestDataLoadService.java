package org.demo.documentation.feature.actions.custom;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyEntity6111TestDataLoadService {

	@Autowired
	MyEntity6111Repository repository;

	@Autowired
	MyEntity6111AssigneeRepository assigneeRepository;

	@Autowired
	MyEntity6111DeleteLogRepository deleteLogRepository;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		deleteLogRepository.deleteAll();
		repository.save(new MyEntity6111().setName("Request #1").setStatus(StatusEnum.NEW));
		repository.save(new MyEntity6111().setName("Request #2").setStatus(StatusEnum.NEW));
		repository.save(new MyEntity6111().setName("Request #3").setStatus(StatusEnum.NEW));
		assigneeRepository.deleteAll();
		assigneeRepository.save(new MyEntity6111Assignee().setName("Alice"));
		assigneeRepository.save(new MyEntity6111Assignee().setName("Bob"));
	}

}
