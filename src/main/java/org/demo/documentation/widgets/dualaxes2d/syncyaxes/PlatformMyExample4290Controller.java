package org.demo.documentation.widgets.dualaxes2d.syncyaxes;

import lombok.Getter;
import org.cxbox.core.crudma.bc.EnumBcIdentifier;
import org.cxbox.core.crudma.bc.impl.AbstractEnumBcSupplier;
import org.cxbox.core.crudma.bc.impl.BcDescription;
import org.springframework.stereotype.Component;

@Getter
public enum PlatformMyExample4290Controller implements EnumBcIdentifier {

	myExampleBc4290(MyExample4290Service.class);

	public static final EnumBcIdentifier.Holder<PlatformMyExample4290Controller> Holder = new Holder<>(
			PlatformMyExample4290Controller.class);

	private final BcDescription bcDescription;

	PlatformMyExample4290Controller(String parentName, Class<?> serviceClass, boolean refresh) {
		this.bcDescription = buildDescription(parentName, serviceClass, refresh);
	}

	PlatformMyExample4290Controller(Class<?> serviceClass) {
		this(null, serviceClass, false);
	}

	@Component
	public static class BcSupplier extends AbstractEnumBcSupplier<PlatformMyExample4290Controller> {

		public BcSupplier() {
			super(PlatformMyExample4290Controller.Holder);
		}
	}
}
