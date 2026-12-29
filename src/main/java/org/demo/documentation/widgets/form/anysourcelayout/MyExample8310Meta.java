package org.demo.documentation.widgets.form.anysourcelayout;

import org.cxbox.core.crudma.bc.impl.BcDescription;
import org.cxbox.core.dto.rowmeta.FieldsMeta;
import org.cxbox.core.dto.rowmeta.RowDependentFieldsMeta;
import org.cxbox.core.service.rowmeta.AnySourceFieldMetaBuilder;
import org.demo.repository.metabuilder.buildrowdependentmeta.isfieldchangenow.anysource.MyExample3420DTO;
import org.demo.repository.metabuilder.buildrowdependentmeta.isfieldchangenow.anysource.MyExample3420DTO_;
import org.springframework.stereotype.Service;

@Service
public class MyExample8310Meta extends AnySourceFieldMetaBuilder<MyExample3420DTO> {

	@Override
	public void buildIndependentMeta(FieldsMeta<MyExample3420DTO> fields, BcDescription bcDescription, String parentId) {
		fields.setForceActive(MyExample3420DTO_.customField);
		fields.setForceActive(MyExample3420DTO_.customFieldNew);
		fields.setForceActive(MyExample3420DTO_.product);
	}

	@Override
	public void buildRowDependentMeta(RowDependentFieldsMeta<MyExample3420DTO> fields, BcDescription bcDescription,
									  String id, String parentId) {
		fields.setEnabled(MyExample3420DTO_.customField);
		fields.setEnabled(MyExample3420DTO_.customFieldNew);
		fields.setEnabled(MyExample3420DTO_.product);

		if (fields.isFieldChangedNow(fields, MyExample3420DTO_.customField)
				|| fields.isFieldChangedNow(fields, MyExample3420DTO_.customFieldNew)) {
			var customer = fields.getCurrentValue(MyExample3420DTO_.customField).orElse("");
			var city = fields.getCurrentValue(MyExample3420DTO_.customFieldNew).orElse("");
			fields.setCurrentValue(MyExample3420DTO_.street, shipmentLabel(customer, city));
		}
		if (fields.isFieldChangedNow(fields, MyExample3420DTO_.product)) {
			var product = fields.getCurrentValue(MyExample3420DTO_.product).orElse("");
			fields.setCurrentValue(MyExample3420DTO_.descriptionProduct, productSummary(product));
		}
	}

	static String shipmentLabel(String customer, String city) {
		return customer + " / " + city;
	}

	static String productSummary(String product) {
		return "Product: " + product;
	}
}
