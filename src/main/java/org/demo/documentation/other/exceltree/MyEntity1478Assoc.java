package org.demo.documentation.other.exceltree;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.model.core.entity.BaseEntity;

/** CXBOX-1478: the records of the AssocTreePopup. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class MyEntity1478Assoc extends BaseEntity {

	@Column
	private String customField;

	@Column
	private Long customFieldNumber;

	@Column
	private Long parentId;

	@OneToMany(mappedBy = "parentId", fetch = FetchType.LAZY)
	private List<MyEntity1478Assoc> children = new ArrayList<>();

}
