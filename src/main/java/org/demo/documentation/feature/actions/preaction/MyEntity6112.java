package org.demo.documentation.feature.actions.preaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.model.core.entity.BaseEntity;
import org.demo.documentation.feature.actions.custom.enums.StatusEnum;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class MyEntity6112 extends BaseEntity {

	@Column
	private String name;

	@Enumerated(value = EnumType.STRING)
	@Column
	private StatusEnum status;

}
