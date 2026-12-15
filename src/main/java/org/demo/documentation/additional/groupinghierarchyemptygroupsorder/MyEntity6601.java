package org.demo.documentation.additional.groupinghierarchyemptygroupsorder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.model.core.entity.BaseEntity;
import org.demo.documentation.additional.groupinghierarchyemptygroupsorder.enums.CustomFieldDictionaryEnum;
import org.demo.documentation.additional.groupinghierarchyemptygroupsorder.enums.CustomFieldDictionaryLevelTwoEnum;


@Entity
@Getter
@Setter
@NoArgsConstructor
public class MyEntity6601 extends BaseEntity {
	@Column
	private String customField;
	@Enumerated(value = EnumType.STRING)
	@Column
	private CustomFieldDictionaryEnum customFieldDictionary;
	@Enumerated(value = EnumType.STRING)
	@Column
	private CustomFieldDictionaryLevelTwoEnum customFieldDictionaryLevelTwo;
}