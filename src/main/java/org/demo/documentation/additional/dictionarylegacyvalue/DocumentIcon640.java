package org.demo.documentation.additional.dictionarylegacyvalue;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.cxbox.api.data.dto.rowmeta.Icon;

@RequiredArgsConstructor
@Getter
public enum DocumentIcon640 implements Icon {
	FILE_PROTECT("file-protect"),
	TOOL("tool"),
	CONTACTS("contacts"),
	PAPER_CLIP("paper-clip #0cbfe9");

	private final String icon;

}
