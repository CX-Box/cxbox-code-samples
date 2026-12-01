package org.demo.documentation.widgets.property.filtration.filtergroup;

import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.documentation.widgets.property.filtration.filtergroup.forassoc.MyEntity3623;
import org.demo.documentation.widgets.property.filtration.filtergroup.forassoc.MyEntity3623Repository;
import org.demo.documentation.widgets.property.filtration.filtergroup.forpicklist.MyEntity3630;
import org.demo.documentation.widgets.property.filtration.filtergroup.forpicklist.MyEntity3630PickRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyEntity3616TestDataLoadService {

	@Autowired
	MyEntity3616Repository repository;

	@Autowired
	MyEntity3623Repository repository3623;

	@Autowired
	MyEntity3630PickRepository repository3630;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository3623.deleteAll();
		repository.save(new MyEntity3616().setCustomField("test data").setCustomFieldNew("test data new"));
		repository.save(new MyEntity3616().setCustomField("test data 2").setCustomFieldNew("test data new 2"));
		repository.save(new MyEntity3616().setCustomField("test data 3").setCustomFieldNew("test data new 3"));
		repository.save(new MyEntity3616().setCustomField("test data 4").setCustomFieldNew("test data new 4"));
		repository.save(new MyEntity3616().setCustomField("test data 5").setCustomFieldNew("test data new 5"));
		repository.save(new MyEntity3616().setCustomField("test data 6").setCustomFieldNew("test data new 6"));
		repository.save(new MyEntity3616().setCustomField("test data 7").setCustomFieldNew("test data new 7"));

		repository3623.save(new MyEntity3623().setCustomField("test data"));
		repository3623.save(new MyEntity3623().setCustomField("test data 2"));
		repository3623.save(new MyEntity3623().setCustomField("test data 4"));
		repository3623.save(new MyEntity3623().setCustomField("test data 4"));
		repository3623.save(new MyEntity3623().setCustomField("test data 5"));
		repository3623.save(new MyEntity3623().setCustomField("test data 6"));
		repository3623.save(new MyEntity3623().setCustomField("test data 3"));

		repository3630.save(new MyEntity3630().setCustomField("test data"));
		repository3630.save(new MyEntity3630().setCustomField("test data2"));
		repository3630.save(new MyEntity3630().setCustomField("test data"));

		// the tree tab: the first record is the root, the others are its children
		List<MyEntity3616> all = repository.findAll();
		all.stream().skip(1).forEach(e -> repository.save(e.setParentId(all.get(0).getId())));

		// the AssocTreePopup tab: the first record of the popup is the root, the others are its children
		List<MyEntity3623> allAssoc = repository3623.findAll();
		allAssoc.stream().skip(1).forEach(e -> repository3623.save(e.setParentId(allAssoc.get(0).getId())));

		// the PickTreePopup tab: the first record of the popup is the root, the others are its children
		List<MyEntity3630> allPick = repository3630.findAll();
		allPick.stream().skip(1).forEach(e -> repository3630.save(e.setParentId(allPick.get(0).getId())));
	}

}