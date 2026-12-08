package org.demo.documentation.feature.actions.custom;

import lombok.Getter;
import org.cxbox.api.data.BcIdentifier;
import org.cxbox.core.crudma.bc.EnumBcIdentifier;
import org.cxbox.core.crudma.bc.impl.AbstractEnumBcSupplier;
import org.cxbox.core.crudma.bc.impl.BcDescription;
import org.springframework.stereotype.Component;


@Getter
public enum PlatformMyExample6111Controller implements EnumBcIdentifier {

	myExampleBc6111(MyExample6111Service.class),
	myExampleBc6111Assignee(myExampleBc6111, MyExample6111AssigneeService.class),
	myExampleBc6111DeleteLog(MyExample6111DeleteLogService.class);

	public static final EnumBcIdentifier.Holder<PlatformMyExample6111Controller> Holder = new Holder<>(
			PlatformMyExample6111Controller.class);

	private final BcDescription bcDescription;

	PlatformMyExample6111Controller(String parentName, Class<?> serviceClass, boolean refresh) {
		this.bcDescription = buildDescription(parentName, serviceClass, refresh);
	}

	PlatformMyExample6111Controller(String parentName, Class<?> serviceClass) {
		this(parentName, serviceClass, false);
	}

	PlatformMyExample6111Controller(BcIdentifier parent, Class<?> serviceClass, boolean refresh) {
		this(parent == null ? null : parent.getName(), serviceClass, refresh);
	}

	PlatformMyExample6111Controller(BcIdentifier parent, Class<?> serviceClass) {
		this(parent, serviceClass, false);
	}

	PlatformMyExample6111Controller(Class<?> serviceClass, boolean refresh) {
		this((String) null, serviceClass, refresh);
	}

	PlatformMyExample6111Controller(Class<?> serviceClass) {
		this((String) null, serviceClass, false);
	}

	@Component
	public static class BcSupplier extends AbstractEnumBcSupplier<PlatformMyExample6111Controller> {

		public BcSupplier() {
			super(PlatformMyExample6111Controller.Holder);
		}

	}

}
