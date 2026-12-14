package org.demo.documentation.fields.multifield.filtrationenum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.model.core.entity.BaseEntity;
import org.demo.documentation.fields.multifield.filtrationenum.enums.CustomField361RadioEnum;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class MyEntity361 extends BaseEntity {

	@Enumerated(value = EnumType.STRING)
	@Column
	private CustomField361RadioEnum customFieldRadio;

	@Column
	private String customFieldAdditional;
}
