package org.demo.documentation.additional.dictionarylegacyvalue;

import lombok.Getter;
import org.cxbox.api.data.BcIdentifier;
import org.cxbox.core.crudma.bc.EnumBcIdentifier;
import org.cxbox.core.crudma.bc.impl.AbstractEnumBcSupplier;
import org.cxbox.core.crudma.bc.impl.BcDescription;
import org.springframework.stereotype.Component;

/**
 * Dictionary field with a value that is absent from the field meta values (CXBOX-640): the value is stored in the record,
 * but is excluded from the dictionary, while its icon is still known.
 */
@Getter
public enum CxboxMyExample640Controller implements EnumBcIdentifier {

	// @formatter:off
	myexample640(MyExample640Service.class);
	// @formatter:on

	public static final Holder<CxboxMyExample640Controller> Holder = new Holder<>(CxboxMyExample640Controller.class);

	private final BcDescription bcDescription;

	CxboxMyExample640Controller(String parentName, Class<?> serviceClass, boolean refresh) {
		this.bcDescription = buildDescription(parentName, serviceClass, refresh);
	}

	CxboxMyExample640Controller(String parentName, Class<?> serviceClass) {
		this(parentName, serviceClass, false);
	}

	CxboxMyExample640Controller(BcIdentifier parent, Class<?> serviceClass, boolean refresh) {
		this(parent == null ? null : parent.getName(), serviceClass, refresh);
	}

	CxboxMyExample640Controller(BcIdentifier parent, Class<?> serviceClass) {
		this(parent, serviceClass, false);
	}

	CxboxMyExample640Controller(Class<?> serviceClass, boolean refresh) {
		this((String) null, serviceClass, refresh);
	}

	CxboxMyExample640Controller(Class<?> serviceClass) {
		this((String) null, serviceClass, false);
	}

	@Component
	public static class BcSupplier extends AbstractEnumBcSupplier<CxboxMyExample640Controller> {

		public BcSupplier() {
			super(CxboxMyExample640Controller.Holder);
		}

	}

}
