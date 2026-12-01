package org.demo.documentation.widgets.property.filtration.filtergroupsave;

import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.documentation.widgets.property.filtration.filtergroupsave.enums.CustomFieldDictionaryEnum;
import org.demo.documentation.widgets.property.filtration.filtergroupsave.forassoc.MyEntity3624;
import org.demo.documentation.widgets.property.filtration.filtergroupsave.forassoc.MyEntity3624Repository;
import org.demo.documentation.widgets.property.filtration.filtergroupsave.forpicklist.MyEntity3618Pick;
import org.demo.documentation.widgets.property.filtration.filtergroupsave.forpicklist.MyEntity3618PickRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyEntity3618TestDataLoadService {

	@Autowired
	MyEntity3618Repository repository;

	@Autowired
	MyEntity3624Repository repository3624;

	@Autowired
	MyEntity3618PickRepository repository3618Pick;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 5").setCustomFieldNew("test data new"));
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.LOW).setCustomField("test data 2").setCustomFieldNew("test data new 2"));
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 3").setCustomFieldNew("test data new 3"));
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.MIDDLE).setCustomField("test data 5").setCustomFieldNew("test data new 4"));
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 5").setCustomFieldNew("test data new 5"));
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.MIDDLE).setCustomField("test data 6").setCustomFieldNew("test data new 6"));
		repository.save(new MyEntity3618().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 7").setCustomFieldNew("test data new 7"));

		// the popup of the AssocListPopup and AssocTreePopup tabs has its own copy of the dictionary enum
		var assocHigh = org.demo.documentation.widgets.property.filtration.filtergroupsave.forassoc.enums.CustomFieldDictionaryEnum.HIGH;
		var assocMiddle = org.demo.documentation.widgets.property.filtration.filtergroupsave.forassoc.enums.CustomFieldDictionaryEnum.MIDDLE;
		var assocLow = org.demo.documentation.widgets.property.filtration.filtergroupsave.forassoc.enums.CustomFieldDictionaryEnum.LOW;
		repository3624.deleteAll();
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocHigh).setCustomField("test data 5").setCustomFieldNew("test data new"));
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocLow).setCustomField("test data 2").setCustomFieldNew("test data new 2"));
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocHigh).setCustomField("test data 3").setCustomFieldNew("test data new 3"));
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocMiddle).setCustomField("test data 5").setCustomFieldNew("test data new 4"));
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocHigh).setCustomField("test data 5").setCustomFieldNew("test data new 5"));
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocMiddle).setCustomField("test data 6").setCustomFieldNew("test data new 6"));
		repository3624.save(new MyEntity3624().setCustomFieldDictionary(assocLow).setCustomField("test data 7").setCustomFieldNew("test data new 7"));

		repository3618Pick.deleteAll();
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 5").setCustomFieldNew("test data new"));
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.LOW).setCustomField("test data 2").setCustomFieldNew("test data new 2"));
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 3").setCustomFieldNew("test data new 3"));
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.MIDDLE).setCustomField("test data 5").setCustomFieldNew("test data new 4"));
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.HIGH).setCustomField("test data 5").setCustomFieldNew("test data new 5"));
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.MIDDLE).setCustomField("test data 6").setCustomFieldNew("test data new 6"));
		repository3618Pick.save(new MyEntity3618Pick().setCustomFieldDictionary(CustomFieldDictionaryEnum.LOW).setCustomField("test data 7").setCustomFieldNew("test data new 7"));

		// the tree tab: the first record is the root, the others are its children
		List<MyEntity3618> all = repository.findAll();
		all.stream().skip(1).forEach(e -> repository.save(e.setParentId(all.get(0).getId())));

		// the AssocTreePopup tab: the first record of the popup is the root, the others are its children
		List<MyEntity3624> allAssoc = repository3624.findAll();
		allAssoc.stream().skip(1).forEach(e -> repository3624.save(e.setParentId(allAssoc.get(0).getId())));

		// the PickTreePopup tab: the first record of the popup is the root, the others are its children
		List<MyEntity3618Pick> allPick = repository3618Pick.findAll();
		allPick.stream().skip(1).forEach(e -> repository3618Pick.save(e.setParentId(allPick.get(0).getId())));
	}

}