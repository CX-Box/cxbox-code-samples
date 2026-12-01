package org.demo.documentation.other.exceltree;

import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** CXBOX-1478: 1 root record and 4 children in every business component, so the export has more rows than one node. */
@Service
public class MyEntity1478TestDataLoadService {

	@Autowired
	MyEntity1478Repository repository;

	@Autowired
	MyEntity1478AssocRepository repositoryAssoc;

	@Autowired
	MyEntity1478PickRepository repositoryPick;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));

		repositoryAssoc.deleteAll();
		for (int i = 1; i <= 5; i++) {
			repositoryAssoc.save(new MyEntity1478Assoc().setCustomField("assoc data " + i).setCustomFieldNumber((long) i * 10));
		}
		List<MyEntity1478Assoc> assoc = repositoryAssoc.findAll();
		assoc.stream().skip(1).forEach(e -> repositoryAssoc.save(e.setParentId(assoc.get(0).getId())));

		repositoryPick.deleteAll();
		for (int i = 1; i <= 5; i++) {
			repositoryPick.save(new MyEntity1478Pick().setCustomField("pick data " + i).setCustomFieldNumber((long) i * 100));
		}
		List<MyEntity1478Pick> pick = repositoryPick.findAll();
		pick.stream().skip(1).forEach(e -> repositoryPick.save(e.setParentId(pick.get(0).getId())));

		repository.deleteAll();
		for (int i = 1; i <= 5; i++) {
			repository.save(new MyEntity1478().setCustomField("tree data " + i).setCustomFieldNumber((long) i));
		}
		List<MyEntity1478> all = repository.findAll();
		all.stream().skip(1).forEach(e -> repository.save(e.setParentId(all.get(0).getId())));
	}

}
