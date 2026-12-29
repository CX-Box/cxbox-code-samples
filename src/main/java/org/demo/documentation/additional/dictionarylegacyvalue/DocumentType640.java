package org.demo.documentation.additional.dictionarylegacyvalue;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.cxbox.api.data.dto.rowmeta.Icon;

@Getter
@AllArgsConstructor
public enum DocumentType640 {

	POLICY("Policy", DocumentIcon640.FILE_PROTECT),
	TECHNICAL("Technical", DocumentIcon640.TOOL),
	LEGAL("Legal", DocumentIcon640.CONTACTS),
	/**
	 * A legacy value: it is excluded from the dictionary (see {@link MyExample640Meta}), but is still stored in old records
	 */
	REFERENCE("Reference", DocumentIcon640.PAPER_CLIP);

	@JsonValue
	private final String value;

	private final Icon icon;

	public static Map<DocumentType640, Icon> iconMap() {
		return Arrays.stream(DocumentType640.values()).collect(Collectors.toMap(e -> e, e -> e.icon));
	}

}
