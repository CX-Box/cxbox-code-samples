package org.demo.documentation.feature.drilldown.drilldownkeytypekey;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyEntity3632TestDataLoadService {

	@Autowired
	MyEntity3632Repository repository;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository.save(new MyEntity3632().setCustomField("No link: drillDown false, the drillDownKey field has a value")
				.setCustomFieldLink("#/screen/myexample3632/view/myexample3632form")
				.setCustomFieldLinkType("relativeNew"));
		repository.save(new MyEntity3632().setCustomField("No link: drillDown false, the drillDownKey field has a value")
				.setCustomFieldLink("https://cxbox.org/")
				.setCustomFieldLinkType("externalNew"));
		repository.save(new MyEntity3632().setCustomField("No link: drillDown false, the drillDownKey field is empty")
				.setCustomFieldLink("screen/myexample3632/view/myexample3632form"));
		repository.save(new MyEntity3632().setCustomField("No link: drillDown false, the drillDownKey field has a value")
				.setCustomFieldLink("data:text/plain,CXBOX-1050")
				.setCustomFieldLinkType("external"));
	}

}
