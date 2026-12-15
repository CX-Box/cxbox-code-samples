package org.demo.documentation.fields.fileupload.inlinepreview;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.cxbox.api.service.session.InternalAuthorizationService;
import org.demo.services.SampleFiles;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MyEntity159TestDataLoadService {

	private final MyEntity159Repository repository;

	private final InternalAuthorizationService authzService;

	private final SampleFiles sampleFiles;

	@Transactional
	@PostConstruct
	public void load() {
		authzService.loginAs(authzService.createAuthentication(InternalAuthorizationService.VANILLA));
		repository.deleteAll();
		var document = sampleFiles.contract().getData();
		var image = sampleFiles.floorPlan().getData();
		repository.save(new MyEntity159()
				.setDocument(document.getName())
				.setDocumentId(document.getId())
				.setImage(image.getName())
				.setImageId(image.getId()));
	}

}
