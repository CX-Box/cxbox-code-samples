package org.demo.documentation.fields.fileupload.inlinepreview;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.model.core.entity.BaseEntity;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class MyEntity159 extends BaseEntity {

	@Column
	private String document;

	@Column
	private String documentId;

	@Column
	private String image;

	@Column
	private String imageId;

	@Column
	private String emptyDocument;

	@Column
	private String emptyDocumentId;

}
