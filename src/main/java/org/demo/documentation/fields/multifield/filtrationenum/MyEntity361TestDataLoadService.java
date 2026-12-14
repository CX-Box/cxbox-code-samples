package org.demo.documentation.fields.multifield.filtrationenum;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.documentation.fields.multifield.filtrationenum.enums.CustomField361RadioEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyEntity361TestDataLoadService {

	@Autowired
	MyEntity361Repository repository;

	@Autowired
	InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository.save(new MyEntity361()
				.setCustomFieldRadio(CustomField361RadioEnum.HIGH)
				.setCustomFieldAdditional("Data 1")
		);
		repository.save(new MyEntity361()
				.setCustomFieldRadio(CustomField361RadioEnum.MIDDLE)
				.setCustomFieldAdditional("Data 2")
		);
		repository.save(new MyEntity361()
				.setCustomFieldRadio(CustomField361RadioEnum.LOW)
				.setCustomFieldAdditional("Data 3")
		);
		repository.save(new MyEntity361()
				.setCustomFieldRadio(CustomField361RadioEnum.HIGH)
				.setCustomFieldAdditional("Data 4")
		);
	}

}
