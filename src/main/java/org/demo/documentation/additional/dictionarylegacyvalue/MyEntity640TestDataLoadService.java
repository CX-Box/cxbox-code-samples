package org.demo.documentation.additional.dictionarylegacyvalue;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MyEntity640TestDataLoadService {

	private final MyEntity640Repository repository;

	private final InternalAuthorizationService authzService;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		repository.save(new MyEntity640().setTitle("Policy document").setDocument(DocumentType640.POLICY));
		repository.save(new MyEntity640().setTitle("Technical document").setDocument(DocumentType640.TECHNICAL));
		// REFERENCE is a legacy value: it is stored, but it is not in the values of the field meta
		repository.save(new MyEntity640().setTitle("Legacy document").setDocument(DocumentType640.REFERENCE));
	}

}
