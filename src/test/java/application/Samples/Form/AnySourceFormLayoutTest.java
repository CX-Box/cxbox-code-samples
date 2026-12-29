package application.Samples.Form;

import application.config.BaseTestForSamples;
import application.config.props.Env;
import core.element.screen.view.PlatformView;
import core.element.widget.form.PlatformFormWidget;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;

import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.by;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.refresh;
import static com.codeborne.selenide.Selenide.screenshot;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("Samples")
@Tag("Samples")
@Tag("Form")
class AnySourceFormLayoutTest extends BaseTestForSamples {

	// CXBOX-310
	@Test
	@DisplayName("A separate Save validates and persists fields from two AnySource forms")
	void saveBothForms() {
		var view = openLayout("myexample8310split", "Customer details");
		var customers = view.form("Customer details");
		var products = view.form("Product details");
		var actions = view.form("Order actions").actions();
		actions.click("Add");
		checkValue(customers, "Customer", "New customer");
		customers.input("City").setValue("Bristol");
		checkValue(products, "Shipment label", "New customer / Bristol");
		actions.click("Save");
		actions.action("Delete").element().shouldBe(visible, enabled);
		var orderId = view.listInline("Orders").element().$("tr.ant-table-row-selected")
				.shouldBe(visible).getAttribute("data-row-key");
		assertThat(orderId).isNotBlank();
		try {
			customers.input("Customer").setValue("X");
			checkValue(products, "Shipment label", "X / Bristol");
			products.input("Product").setValue("Y");
			checkValue(customers, "Product summary", "Product: Y");
			actions.click("Save");
			customers.input("Customer").checkRequired(message ->
					assertThat(message).isEqualTo("Customer must contain at least three characters."));
			products.input("Product").checkRequired(message ->
					assertThat(message).isEqualTo("Product must contain at least three characters."));
			screenshot("CXBOX-310-validation");

			refresh();
			selectOrder(view, orderId);
			checkValue(customers, "Customer", "New customer");
			checkValue(products, "Product", "New product");

			customers.input("Customer").setValue("Northwind");
			checkValue(products, "Shipment label", "Northwind / Bristol");
			customers.input("City").setValue("Leeds");
			checkValue(products, "Shipment label", "Northwind / Leeds");
			products.input("Product").setValue("Office supplies");
			checkValue(customers, "Product summary", "Product: Office supplies");
			actions.click("Save");
			actions.action("Save").element().shouldBe(visible, enabled);

			refresh();
			selectOrder(view, orderId);
			checkValue(customers, "Customer", "Northwind");
			checkValue(customers, "City", "Leeds");
			checkValue(products, "Product", "Office supplies");
			checkValue(products, "Shipment label", "Northwind / Leeds");
			checkValue(customers, "Product summary", "Product: Office supplies");
			screenshot("CXBOX-310-after");
		} finally {
			selectOrder(view, orderId);
			actions.click("Delete");
		}
	}

	// CXBOX-310
	@ParameterizedTest(name = "{0}")
	@CsvSource({
			"One form, myexample8310combined, Order details, Order details, Order details",
			"Three forms, myexample8310separate, Customer, City, Product"
	})
	@DisplayName("The same three forceActive inputs update dependent fields before Save")
	void forceActiveInOneAndThreeForms(String layout, String viewName, String customerForm, String cityForm, String productForm) {
		var view = openLayout(viewName, customerForm);
		var customer = view.form(customerForm);
		var city = view.form(cityForm);
		var product = view.form(productForm);
		var actions = view.form("Order actions").actions();
		actions.click("Add");
		checkValue(customer, "Customer", "New customer");
		try {
			customer.input("Customer").setValue("Northwind");
			checkValue(product, "Shipment label", "Northwind / London");
			city.input("City").setValue("Bristol");
			checkValue(product, "Shipment label", "Northwind / Bristol");
			product.input("Product").setValue("Office supplies");
			checkValue(city, "Product summary", "Product: Office supplies");
		} finally {
			actions.click("Cancel");
		}
	}

	private static PlatformView openLayout(String viewName, String firstFormTitle) {
		open(Env.uri().resolve("#/screen/myexample8310/view/" + viewName).toString());
		$(by("data-test-widget-title", firstFormTitle)).shouldBe(visible, Duration.ofSeconds(15));
		return new PlatformView();
	}

	private static void checkValue(PlatformFormWidget form, String label, String value) {
		form.input(label).element().$("input").shouldHave(exactValue(value));
	}

	private static void selectOrder(PlatformView view, String orderId) {
		view.listInline("Orders").element().$(by("data-row-key", orderId)).shouldBe(visible).click();
	}
}
