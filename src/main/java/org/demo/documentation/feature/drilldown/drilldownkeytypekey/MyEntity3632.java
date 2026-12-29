package org.demo.documentation.feature.drilldown.drilldownkeytypekey;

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
public class MyEntity3632 extends BaseEntity {

	@Column
	private String customField;

	// the drilldown link of the record: a route of the application or an absolute link
	@Column
	private String customFieldLink;

	// the type of the drilldown link of the record: a drilldown type ("externalNew", "relativeNew" and others) or empty —
	// then the type of the meta
	@Column
	private String customFieldLinkType;

}
