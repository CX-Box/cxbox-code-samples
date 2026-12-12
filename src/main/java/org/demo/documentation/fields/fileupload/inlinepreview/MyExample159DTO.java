package org.demo.documentation.fields.fileupload.inlinepreview;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;

@Getter
@Setter
@NoArgsConstructor
public class MyExample159DTO extends DataResponseDTO {

	private String document;

	private String documentId;

	private String image;

	private String imageId;

	public MyExample159DTO(MyEntity159 entity) {
		this.id = entity.getId().toString();
		this.document = entity.getDocument();
		this.documentId = entity.getDocumentId();
		this.image = entity.getImage();
		this.imageId = entity.getImageId();
	}

}
