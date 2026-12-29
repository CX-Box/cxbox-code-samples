package application.Samples;

import application.config.BaseTestForSamples;
import application.config.props.Env;
import core.config.selenide.BrowserDevTools;
import core.element.widget.list.realization.inline.list.PlatformListRowInline;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import com.codeborne.selenide.HighlightOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import java.io.File;
import java.time.Duration;
import java.util.List;
import lombok.SneakyThrows;
import core.config.Constants;
import core.element.PlatformApp;
import core.util.DocShots;
import core.element.widget.form.PlatformInlineFormWidget;
import core.element.widget.list.realization.inline.list.PlatformListRowsInline;
import core.element.widget.list.realization.inline.list.PlatformListWidgetInline;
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

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checking the functions for bug fix")
@Epic("Samples")
@Tag("Samples")
public class BugFixTests extends BaseTestForSamples {

	private static final String DRILLDOWN_SCREEN = "Feature Drilldown drillDownKey";
	private static final String DRILLDOWN_ARTICLE = "features/element/drilldown";
	private static final String KEY_TARGET = "#/screen/myexample3627/view/myexample3627key/myexample3627/";

	private static PlatformListRowInline keyOnlyRow() {
		return PlatformApp.screen(DRILLDOWN_SCREEN)
				.secondLevelView("drillDownKey without drillDown in rowMeta")
				.listInline("List: drillDownKey without drillDown in rowMeta")
				.rows().row(0);
	}

	//CXBOX-297
	@Test
	@Feature(DRILLDOWN_ARTICLE)
	@Severity(CRITICAL)
	@Tag("Feature")
	@Tag("Positive")
	@DisplayName("Without drillDown in rowMeta the click opens the selected record")
	@Description("Neither the record nor rowMeta specifies a link type. Clicking the field opens the selected record in the current tab.")
	public void keyWithoutSetDrilldownClick() {
		var row = keyOnlyRow();
		row.input("Custom Field")
				.drilldown(url -> assertThat(url).isEqualTo(Env.uri().resolve(KEY_TARGET + row.recordId()).toString()));
	}

	//CXBOX-297
	@Test
	@Feature(DRILLDOWN_ARTICLE)
	@Severity(CRITICAL)
	@Tag("Feature")
	@Tag("Positive")
	@DisplayName("Without drillDown in rowMeta the tooltip opens the selected record in a new tab")
	@Description("When no link type is specified, \"Open link in new tab\" treats the URL from drillDownKey as an internal route and opens the selected record in a new tab.")
	public void keyWithoutSetDrilldownInNewTab() {
		var row = keyOnlyRow();
		row.input("Custom Field").drilldownInNewTab(url -> assertThat(url).contains(KEY_TARGET + row.recordId()));
	}

	//CXBOX-297
	@Test
	@Feature(DRILLDOWN_ARTICLE)
	@Severity(CRITICAL)
	@Tag("Feature")
	@Tag("Positive")
	@DisplayName("Without drillDown in rowMeta the tooltip copies the selected record link")
	@Description("When no link type is specified, \"Copy link address\" copies the full internal URL, including the selected record ID.")
	public void keyWithoutSetDrilldownCopy() {
		BrowserDevTools.grantClipboardPermission(Env.uri());
		var row = keyOnlyRow();
		String expected = Env.uri().resolve("/" + KEY_TARGET + row.recordId()).toString();
		row.input("Custom Field").copyDrilldownLink(url -> assertThat(url).isEqualTo(expected));
	}

	//CXBOX-297
	@Test
	@Feature(DRILLDOWN_ARTICLE)
	@Severity(CRITICAL)
	@Tag("Feature")
	@Tag("Positive")
	@DisplayName("A field in a Form block opens the same record by drillDownKey")
	@Description("The record link and the rowMeta link lead to different views. The target shows the original field value.")
	public void formBlockByDrillDownKey() {
		var field = PlatformApp.screen(DRILLDOWN_SCREEN)
				.secondLevelView("Form with a block")
				.form("Form: drillDownKey in a block")
				.input("Link from drillDownKey, not from rowMeta");
		String original = field.getValue();
		assertThat(original).isNotBlank();
		field.drilldown(url -> assertThat(url).contains(KEY_TARGET));
		PlatformApp.currentScreen().view().info("Opened by drillDownKey")
				.input("Custom Field").checkValue(value -> assertThat(value).isEqualTo(original));
	}

	//CXBOX-297
	@Test
	@Feature(DRILLDOWN_ARTICLE)
	@Severity(CRITICAL)
	@Tag("Feature")
	@Tag("Positive")
	@DisplayName("Radio filters by its value and Money sets a lower bound in the same multifield")
	@Description("Click ThreeRE and then 300 in Field_3. Radio keeps only Field_3, Money also includes Field_4 and Field_5.")
	public void multifieldByDrillDownKey() {
		var list = PlatformApp.screen("Drilldown filters")
				.secondLevelView("DrillDown with DrillDownKey")
				.listInline("List (with drilldown filter to self)");

		var group = multifieldOfThirdRecord(list);
		DocShots.png(list.element(), DRILLDOWN_ARTICLE, "multifield4300.png", 1360, 1000);
		group.$$("a").shouldHave(size(2));
		group.$("[data-test-field-type='radio'] a").shouldBe(visible).click();
		list.rows().element().shouldHave(size(1));
		list.rows().row(0).input("Custom Field Input").checkValue(value -> assertThat(value).isEqualTo("Field_3"));

		list.headers().clearFilters();
		multifieldOfThirdRecord(list).$("[data-test-field-type='money'] a").shouldBe(visible).click();
		list.rows().element().shouldHave(size(3));
		assertThat(list.rows().streamCurrentPage().map(row -> row.input("Custom Field Input").getValue()))
				.containsExactlyInAnyOrder("Field_3", "Field_4", "Field_5");
	}

	private static SelenideElement multifieldOfThirdRecord(PlatformListWidgetInline list) {
		list.rows().element().shouldHave(size(5));
		var row = list.rows().streamCurrentPage()
				.filter(r -> "Field_3".equals(r.input("Custom Field Input").getValue()))
				.findFirst().orElseThrow();
		return row.multivalueField("Custom Field Multifield").element().shouldBe(visible);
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

	@Test
	@DisplayName("Multifield filterBy: enum filter shows checkboxes and filters correctly")
	@Description("When a multifield column has filterBy pointing to a radio (enum) column, "
			+ "the filter popup shows checkboxes with enum values instead of a text input, "
			+ "and filters by equalsOneOf on the radio field.")
	public void multifieldFilterByEnum() {
		//CXBOX-996
		var list = PlatformApp.screen("Multifield filtration by enum")
				.secondLevelView("List")
				.listInlineByName("myexample361list");

		assertThat(list.rows().streamCurrentPage().count()).isEqualTo(4);

		list.headers().filter(fb -> fb.radio("Custom multifield", "High"));
		assertThat(list.rows().streamCurrentPage().count()).isEqualTo(2);

		list.headers().filter(fb -> fb.radio("Custom multifield", "Low"));
		assertThat(list.rows().streamCurrentPage().count()).isEqualTo(3);
	}

}
