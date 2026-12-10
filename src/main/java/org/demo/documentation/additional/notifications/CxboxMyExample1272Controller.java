package org.demo.documentation.additional.notifications;

import lombok.Getter;
import org.cxbox.api.data.BcIdentifier;
import org.cxbox.core.crudma.bc.EnumBcIdentifier;
import org.cxbox.core.crudma.bc.impl.AbstractEnumBcSupplier;
import org.cxbox.core.crudma.bc.impl.BcDescription;
import org.springframework.stereotype.Component;

/**
 * Notifications of the bell for the autotests (CXBOX-1272): the action sends several notifications to the current user,
 * as the demo sends them from its actions, so that the window of the bell has more than one page.
 */
@Getter
public enum CxboxMyExample1272Controller implements EnumBcIdentifier {

	// @formatter:off
	myexample1272(MyExample1272Service.class);
	// @formatter:on

	public static final Holder<CxboxMyExample1272Controller> Holder = new Holder<>(CxboxMyExample1272Controller.class);

	private final BcDescription bcDescription;

	CxboxMyExample1272Controller(String parentName, Class<?> serviceClass, boolean refresh) {
		this.bcDescription = buildDescription(parentName, serviceClass, refresh);
	}

	CxboxMyExample1272Controller(String parentName, Class<?> serviceClass) {
		this(parentName, serviceClass, false);
	}

	CxboxMyExample1272Controller(BcIdentifier parent, Class<?> serviceClass, boolean refresh) {
		this(parent == null ? null : parent.getName(), serviceClass, refresh);
	}

	CxboxMyExample1272Controller(BcIdentifier parent, Class<?> serviceClass) {
		this(parent, serviceClass, false);
	}

	CxboxMyExample1272Controller(Class<?> serviceClass, boolean refresh) {
		this((String) null, serviceClass, refresh);
	}

	CxboxMyExample1272Controller(Class<?> serviceClass) {
		this((String) null, serviceClass, false);
	}

	@Component
	public static class BcSupplier extends AbstractEnumBcSupplier<CxboxMyExample1272Controller> {

		public BcSupplier() {
			super(CxboxMyExample1272Controller.Holder);
		}

	}

}
