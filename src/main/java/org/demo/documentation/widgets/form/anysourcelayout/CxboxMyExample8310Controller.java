package org.demo.documentation.widgets.form.anysourcelayout;

import lombok.Getter;
import org.cxbox.core.crudma.bc.EnumBcIdentifier;
import org.cxbox.core.crudma.bc.impl.AbstractEnumBcSupplier;
import org.cxbox.core.crudma.bc.impl.BcDescription;
import org.springframework.stereotype.Component;

@Getter
public enum CxboxMyExample8310Controller implements EnumBcIdentifier {
	myexample8310(MyExample8310Service.class);

	private static final Holder<CxboxMyExample8310Controller> HOLDER =
			new Holder<>(CxboxMyExample8310Controller.class);

	private final BcDescription bcDescription;

	CxboxMyExample8310Controller(Class<?> serviceClass) {
		bcDescription = buildDescription(null, serviceClass, false);
	}

	@Component
	public static class BcSupplier extends AbstractEnumBcSupplier<CxboxMyExample8310Controller> {
		public BcSupplier() {
			super(HOLDER);
		}
	}
}
