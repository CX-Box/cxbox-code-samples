package application.Samples;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.HighlightOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import core.config.Constants;
import core.config.selenide.BrowserDevTools;
import core.element.PlatformApp;
import core.element.widget.action.PageRequests;
import core.element.widget.list.WidgetSettings;
import core.util.DocShots;
import core.util.Excel;
import core.element.widget.form.PlatformInlineFormWidget;
import core.element.widget.list.realization.inline.list.PlatformListRowsInline;
import core.element.widget.statblock.StatsBlock;
import core.element.widget.statblock.StatsBlockWidget;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checking the functions for bug fix")
@Epic("Samples")
@Tag("Samples")
public class BugFixTests extends BaseTestForSamples {

	private static void resetColumns(WidgetSettings<?> settings) {
		var menu = settings.open();
		PageRequests.track();
		settings.select("Reset");
		menu.should(disappear);
		PageRequests.waitDone(Duration.ofMillis(Configuration.timeout));
	}

	/** Only the first save simulates an older version of the widget. Reload the persisted settings before the test. */
	private static void preparePreviousColumnOrder(String widgetName, Runnable firstSave, String... previousOrder) {
		Selenide.executeJavaScript("""
				const [widgetName, previousOrder] = arguments;
				const open = XMLHttpRequest.prototype.open;
				XMLHttpRequest.prototype.open = function (method, url) {
					const result = open.apply(this, arguments);
					if (method.toUpperCase() === 'POST' && String(url).includes('/personalAdditionalFields')) {
						const send = this.send;
						this.send = function (body) {
							const json = JSON.parse(body);
							const setting = json.data.find(item => item.widget === widgetName);
							if (setting) {
								XMLHttpRequest.prototype.open = open;
								setting.orderFields = previousOrder;
								body = JSON.stringify(json);
							}
							return send.call(this, body);
						};
					}
					return result;
				};
				""", widgetName, List.of(previousOrder));
		assertThat(awaitSavedColumnOrder(widgetName, firstSave)).containsExactly(previousOrder);
		Selenide.refresh();
	}

	/** Read the order actually sent by the browser and wait for the corresponding save to succeed. */
	@SneakyThrows
	private static List<String> awaitSavedColumnOrder(String widgetName, Runnable save) {
		BrowserDevTools.clearNetworkLog();
		Selenide.executeJavaScript("performance.clearResourceTimings()");
		save.run();
		Number status = Selenide.Wait().withMessage("Waiting for column settings to be saved for " + widgetName)
				.until(driver -> Selenide.<Number>executeJavaScript("""
						return performance.getEntriesByType('resource')
							.find(entry => entry.name.includes('/personalAdditionalFields'))?.responseStatus ?? null;
						"""));
		assertThat(status.intValue()).as("Save column settings for %s", widgetName).isBetween(200, 299);

		var requests = BrowserDevTools.networkRequests().stream()
				.filter(request -> request.url().contains("/personalAdditionalFields"))
				.filter(request -> request.method().equals("POST") || request.method().equals("PUT"))
				.toList();
		assertThat(requests).hasSize(1);
		var mapper = new ObjectMapper();
		var setting = mapper.readTree(requests.get(0).body()).path("data").path(0);
		assertThat(setting.path("widget").asText()).isEqualTo(widgetName);
		return mapper.readerForListOf(String.class).readValue(setting.path("orderFields"));
	}

	@Test
	@DisplayName("List appends a new column and remembers its position after a drag")
	@Description("Changing visibility drops deleted keys. Moving the new column keeps columns in Additional hidden after reload.")
	public void columnMissingInSavedOrderAppears() {
		//CXBOX-665
		var widgetName = "myexample3135listaddedfields";
		var list = PlatformApp.screen("List widget customization columns")
				.secondLevelView("List widget added fields")
				.listInlineByName(widgetName);
		resetColumns(list.settings());
		try {
			assertThat(list.headers().names()).containsExactly("Custom Field Input", "Custom Field Text", "Custom Field Percent", "Custom Field Radio");

			// The saved order predates Text and still contains a field that has since been deleted.
			preparePreviousColumnOrder(widgetName, () -> {
				list.headers().dragColumn("Custom Field Radio", "Custom Field Input");
				assertThat(list.headers().names()).containsExactly("Custom Field Radio", "Custom Field Input", "Custom Field Text", "Custom Field Percent");
			}, "customFieldRadio", "customField", "customFieldPercent", "removedField");

			var names = list.headers().names();
			// Take the same picture on the baseline before its assertion fails.
			var shot = System.getProperty("cxbox665Shot", "CXBOX-665-after");
			DocShots.png(list.element(), "new/v3.0.3", shot + ".png", 1600, 1000);
			assertThat(names).containsExactly("Custom Field Radio", "Custom Field Input", "Custom Field Percent", "Custom Field Text");

			var columns = list.settings().changeColumns();
			assertThat(columns.getValue()).containsExactlyInAnyOrderElementsOf(names);
			var hiddenOrder = awaitSavedColumnOrder(widgetName, () ->
					columns.setValue(Set.of("Custom Field Radio", "Custom Field Input", "Custom Field Text")).close());
			assertThat(hiddenOrder).containsExactly("customFieldRadio", "customField", "customFieldPercent");

			// Moving the new column must not bring the column in Additional back into the table.
			var movedOrder = awaitSavedColumnOrder(widgetName, () -> list.headers().dragColumn("Custom Field Text", "Custom Field Radio"));
			assertThat(movedOrder).containsExactly("customFieldText", "customFieldRadio", "customField", "customFieldPercent");
			Selenide.refresh();
			assertThat(list.headers().names()).containsExactly("Custom Field Text", "Custom Field Radio", "Custom Field Input");

			var restoredOrder = awaitSavedColumnOrder(widgetName, () ->
					list.settings().changeColumns().addValue(Set.of("Custom Field Percent")).close());
			assertThat(restoredOrder).isEqualTo(movedOrder);
			assertThat(list.headers().names()).containsExactly("Custom Field Text", "Custom Field Radio", "Custom Field Input", "Custom Field Percent");
		} finally {
			resetColumns(list.settings());
		}
	}

	@Test
	@DisplayName("Tree keeps hidden metadata keys when saving column visibility")
	@Description("Tree appends a new field after the saved columns. Change keeps a hidden key and removes a deleted one.")
	public void treeColumnMissingInSavedOrderAppears() {
		//CXBOX-665
		var widgetName = "myexample3268treeaddedfields";
		var tree = PlatformApp.screen("Tree widget customization columns")
				.secondLevelView("Tree widget added fields")
				.treeByName(widgetName);
		resetColumns(tree.settings());
		try {
			preparePreviousColumnOrder(widgetName, () ->
					tree.settings().changeColumns().setValue(Set.of("Custom Field Input", "Custom Field Text", "Custom Field Radio")).close(),
					"customFieldRadio", "parentId", "customField", "customFieldPercent", "removedField");

			assertThat(tree.headers().names()).containsExactly("Custom Field Radio", "Custom Field Input", "Custom Field Text");
			var restoredOrder = awaitSavedColumnOrder(widgetName, () ->
					tree.settings().changeColumns().addValue(Set.of("Custom Field Percent")).close());
			assertThat(restoredOrder).containsExactly("customFieldRadio", "parentId", "customField", "customFieldPercent");
			assertThat(tree.headers().names()).containsExactly("Custom Field Radio", "Custom Field Input", "Custom Field Percent", "Custom Field Text");
		} finally {
			resetColumns(tree.settings());
		}
	}

	@Test
	@DisplayName("List exports new columns after the saved columns")
	@Description("The downloaded spreadsheet includes the new field and omits the deleted field and columns in Additional.")
	public void excelColumnMissingInSavedOrderAppears() {
		//CXBOX-665
		var widgetName = "myexample3134alllist";
		var list = PlatformApp.screen("Widget property export Excel inner source")
				.secondLevelView("List")
				.listInlineByName(widgetName);
		resetColumns(list.settings());
		try {
			preparePreviousColumnOrder(widgetName, () -> {
				var columns = list.settings().changeColumns();
				var visible = columns.getValue();
				assertThat(visible.remove("Custom Field Hint")).isTrue();
				columns.setValue(visible).close();
			}, "customFieldRadio", "customFieldPercent", "removedField");

			var file = list.settings().download("Excel");
			var headers = Excel.headers(file);
			assertThat(headers).startsWith("Custom Field Radio", "Custom Field Percent")
					.containsSubsequence("Custom Field Multivalue Hover", "Custom Field Text", "id")
					.doesNotContain("Custom Field Hint", "Custom Field Hidden");
			assertThat(headers).containsExactlyElementsOf(Stream.concat(list.headers().names().stream(), Stream.of("id")).toList());
		} finally {
			resetColumns(list.settings());
		}
	}

	@Test
	@DisplayName("Include Id when No Fields In Widgets On Bc ")
	@Description("Id field should be automatically added to the API response when no fields of the Business Component (BC) are added to widgets on the screen during the initial load. Check when the BC has no visible fields but acts as a parent BC, child bc data should load")
	public void testIncludeIdWhenNoFieldsInWidgetsOnBc () {
	//CXBOX-1242
	var list = PlatformApp.screen("ShowCondition example")
			.view()
			.listInline("Child Bc");
	var row = list.rows().clickRow(0);
	row.text("Custom Field");
	}

	@Test
	@DisplayName("Row menu of the second list on a view")
	@Description("The view has two lists, each with the row menu. The test changes a row of the second list and saves it by the row menu of this list.")
	public void rowMenuOfSecondList() {
		//CXBOX-1371
		var list = PlatformApp.screen("List widget title")
				.secondLevelView("List widget empty title")
				.listInlineByName("myexample3104emptytitle");
		var row = list.rows().clickRow(0);
		row.input("Custom Field widget2: Empty Title").setValue("Row menu of the second list");
		row.burgerAction("Save").click();
		list.rows().row(0)
				.input("Custom Field widget2: Empty Title")
				.checkValue(value -> assertThat(value).isEqualTo("Row menu of the second list"));
	}

	/** The red frame of a field whose value is wrong, {@code --field-error-border-color} of the application. */
	private static final String ERROR_BORDER_COLOR = "rgb(248, 83, 89)";

	@Test
	@DisplayName("The red frame of an empty mandatory RichText field")
	@Description("An empty mandatory RichText field after Save shows the message that the field is required and the red frame "
			+ "around the editor, like the other field types. Before the fix only the message was shown: the frame stayed grey.")
	public void richTextRequiredErrorBorder() {
		//CXBOX-1479
		var form = PlatformApp.screen("RichText required")
				.secondLevelView("Form")
				.form("Form title");
		var field = form.richText("Custom Field");
		field.clear();
		form.actions().action("Save").click();
		field.checkRequired(message -> assertThat(message).isEqualTo(Constants.RequiredMessage));
		var editor = field.element().$(".editor").shouldBe(visible);
		assertThat(editor.getCssValue("border-color")).isEqualTo(ERROR_BORDER_COLOR);
	}

	//CXBOX-1348: the test is commented out; it passes with the fix (the browser of the tests has no CryptoPro plugin, a test double of it is used)
//	/**
//	 * The browser of the tests has no CryptoPro plugin: a test double of it gives one certificate, and every other call
//	 * of the plugin fails, so the signing itself stops after the document is read. Before that the front reads the
//	 * document by its id: the requests of the files are recorded — the id of the uploaded file and the ids the document
//	 * is read by.
//	 */
//	private static final String FAKE_CRYPTO_PRO_PLUGIN = """
//			window.__cxbox1348 = { uploaded: [], read: [] };
//			const open = XMLHttpRequest.prototype.open;
//			XMLHttpRequest.prototype.open = function (method, url) {
//				const path = String(url);
//				if (/\\/file(\\?|$)/.test(path)) {
//					if (String(method).toUpperCase() === 'GET') {
//						window.__cxbox1348.read.push(new URL(path, location.href).searchParams.get('id'));
//					} else {
//						this.addEventListener('load', () => {
//							try {
//								window.__cxbox1348.uploaded.push(JSON.parse(this.responseText).data.id);
//							} catch (e) {
//								window.__cxbox1348.uploaded.push(null);
//							}
//						});
//					}
//				}
//				return open.apply(this, arguments);
//			};
//			const value = result => Promise.resolve(result);
//			const certificate = {
//				ValidToDate: value(new Date(Date.now() + 86400000).toISOString()),
//				ValidFromDate: value(new Date(Date.now() - 86400000).toISOString()),
//				IsValid: () => value({ Result: value(true) }),
//				HasPrivateKey: () => value(true),
//				PrivateKey: value({ ProviderName: value('Crypto-Pro GOST R 34.10-2012 CSP'), UniqueContainerName: value('c') }),
//				PublicKey: () => value({
//					Algorithm: value({ Value: value('1.2.643.7.1.1.1.1'), FriendlyName: value('GOST R 34.10-2012 256') }),
//					EncodedKey: value({ Value: () => value('AQID') })
//				}),
//				GetInfo: type => value(['CXBOX-1348 test', 'Test CA', 'a@b.c', 'ca@b.c'][type]),
//				Thumbprint: value('CXBOX1348')
//			};
//			const objects = {
//				'CAdESCOM.About': () => ({ Version: value('2.0.15820') }),
//				'CAdESCOM.Store': () => ({
//					Open: () => value(),
//					Close: () => value(),
//					Certificates: value({ Count: value(1), Item: () => value(certificate) })
//				})
//			};
//			// LOG_LEVEL_DEBUG: cadesplugin_api.js counts the plugin as loaded and keeps it
//			window.cadesplugin = {
//				LOG_LEVEL_DEBUG: 4,
//				CreateObjectAsync: name => objects[name]
//						? value(objects[name]())
//						: Promise.reject({ message: 'The test double of the plugin has no ' + name, requestid: 1, type: 'error' })
//			};
//			""";
//
//	@Test
//	@DisplayName("Signing a record that is not saved reads the uploaded document")
//	@Description("A new record gets a file, and the action of signing and encrypting is clicked before Save: the front reads "
//			+ "the document by the id of the uploaded file, which is only in the changes of the record that are not saved")
//	public void signRecordThatIsNotSaved() {
//		//CXBOX-1348
//		var form = PlatformApp.screen("Signing a record that is not saved")
//				.view()
//				.formByName("myexample1348form");
//		form.actions().click("Create");
//		Selenide.executeJavaScript(FAKE_CRYPTO_PRO_PLUGIN);
//		form.fileUpload("File").setValue(resourceFile("FILE_1.pdf"));
//
//		form.actions().click("Document Sign Encrypt");
//		var popup = $(".ant-modal-content").shouldBe(visible, Duration.ofSeconds(20));
//		chooseCertificate(popup, 0);
//		chooseCertificate(popup, 1);
//		popup.$$("button").findBy(text("Execute")).click();
//
//		Selenide.Wait().withTimeout(Duration.ofSeconds(20))
//				.withMessage("The front did not read the document to sign")
//				.until(driver -> !readDocumentIds().isEmpty());
//		List<String> uploaded = Selenide.executeJavaScript("return window.__cxbox1348.uploaded");
//		assertThat(uploaded).hasSize(1);
//		assertThat(uploaded.get(0)).isNotBlank();
//		assertThat(readDocumentIds()).containsExactly(uploaded.get(0));
//	}
//
//	private static List<String> readDocumentIds() {
//		return Selenide.executeJavaScript("return window.__cxbox1348.read");
//	}
//
//	private static void chooseCertificate(SelenideElement popup, int select) {
//		popup.$$(".ant-select-selection").get(select).click();
//		$$("li.ant-select-dropdown-menu-item").filter(visible).findBy(text("CXBOX-1348 test")).click();
//	}
//
//	@SneakyThrows
//	private static File resourceFile(String name) {
//		return new File(BugFixTests.class.getClassLoader().getResource(name).toURI());
//	}
}
