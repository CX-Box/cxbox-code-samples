package org.demo.documentation.feature.drilldown.drilldownkeytypekey;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cxbox.api.data.dto.DataResponseDTO;
import org.cxbox.core.util.filter.SearchParameter;

@Getter
@Setter
@NoArgsConstructor
public class MyExample3632DTO extends DataResponseDTO {

	@SearchParameter(name = "customField")
	private String customField;

	// the meta gives this field the type "inner" without a link, the widget field takes the link with "drillDownKey"
	// and its type with "drillDownTypeKey"
	private String customFieldTypeKey;

	// --8<-- [start:drillDownKey]
	// the drilldown link of the record: a widget field takes it with "drillDownKey": "customFieldRecordLink"
	private String customFieldRecordLink;

	// the type of the drilldown link of the record: a widget field takes it with "drillDownTypeKey": "customFieldRecordLinkType"
	private String customFieldRecordLinkType;
	// --8<-- [end:drillDownKey]

	// the widget field has "drillDownKey" and no "drillDown"
	private String customFieldNoDrillDown;

	// --8<-- [start:optionalLink]
	// the link of the record for the records with a type of the link, empty for the record without it:
	// a field with "drillDownKey" and without "drillDown" is a link only where it is not empty
	private String customFieldOptionalLink;
	// --8<-- [end:optionalLink]

	// On the rowMeta tab a record supplies either a link without a type or a type without a link.
	private String fallbackLink;
	private String withDrillDown;
	private String withoutDrillDown;

	public MyExample3632DTO(MyEntity3632 entity) {
		this.id = entity.getId().toString();
		this.customField = entity.getCustomField();
		// the text tells what the link is and where its type comes from
		String link = entity.getCustomFieldLink();
		String label = link.startsWith("http") ? "Site" : "Route";
		if (link.startsWith("data:")) {
			label = "Copy plain text URL";
		}
		this.customFieldTypeKey = label
				+ (entity.getCustomFieldLinkType() == null
				? ", inner from rowMeta: the record has no type"
				: ", " + entity.getCustomFieldLinkType() + " from the record");
		this.customFieldRecordLink = link;
		this.customFieldRecordLinkType = entity.getCustomFieldLinkType();
		this.customFieldOptionalLink = entity.getCustomFieldLinkType() == null ? null
				: "/screen/myexample3632/view/myexample3632form/" + CxboxMyExample3632Controller.myexample3632 + "/" + this.id;
		// the text tells whether the field is a link and why
		this.customFieldNoDrillDown = this.customFieldOptionalLink == null
				? "No link: the drillDownKey field is empty"
				: "Link: the drillDownKey field has a value";
		this.fallbackLink = customFieldRecordLinkType == null
				? "#/screen/myexample3632/view/myexample3632list/" + CxboxMyExample3632Controller.myexample3632 + "/" + this.id
				: null;
		this.withDrillDown = fallbackLink == null ? "Record form from rowMeta" : "List from the record";
		this.withoutDrillDown = fallbackLink == null ? "No link: the record has no URL" : "List from the record";
	}

}
