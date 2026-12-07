package org.demo.documentation.additional.dictionarylegacyvalue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.cxbox.model.core.entity.BaseEntity;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Accessors(chain = true)
public class MyEntity640 extends BaseEntity {

	@Column
	private String title;

	@Enumerated(value = EnumType.STRING)
	@Column
	private DocumentType640 document;

}
