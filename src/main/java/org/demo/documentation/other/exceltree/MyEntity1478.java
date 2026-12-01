package org.demo.documentation.other.exceltree;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.model.core.entity.BaseEntity;

/** CXBOX-1478: the business example of the Excel export of the tree widgets. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class MyEntity1478 extends BaseEntity {

	@Column
	private String customField;

	@Column
	private Long customFieldNumber;

	/** The Tree tab: the parent record, empty for a root record. */
	@Column
	private Long parentId;

	@OneToMany(mappedBy = "parentId", fetch = FetchType.LAZY)
	private List<MyEntity1478> children = new ArrayList<>();

	@JoinTable(name = "MyEntity1478_MyEntity1478Assoc",
			joinColumns = @JoinColumn(name = "MyEntity1478_id"),
			inverseJoinColumns = @JoinColumn(name = "MyEntity1478Assoc_id")
	)
	@ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
	private List<MyEntity1478Assoc> customFieldMultivalueList = new ArrayList<>();

	@JoinColumn(name = "CUSTOM_FIELD_PICKTREE_ID")
	@ManyToOne
	private MyEntity1478Pick customFieldPicktreeEntity;

}
