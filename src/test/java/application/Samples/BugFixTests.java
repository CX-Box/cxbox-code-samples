package application.Samples;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.HighlightOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import java.io.File;
import java.time.Duration;
import java.util.List;
import lombok.SneakyThrows;
import core.config.Constants;
import core.element.PlatformApp;
import core.element.widget.form.PlatformInlineFormWidget;
import core.element.widget.list.realization.inline.list.PlatformListRowsInline;
import core.element.widget.list.realization.inline.list.PlatformListWidgetInline;
import core.element.widget.statblock.StatsBlock;
import core.element.widget.statblock.StatsBlockWidget;
import core.util.DocShots;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checking the functions for bug fix")
@Epic("Samples")
@Tag("Samples")
public class BugFixTests extends BaseTestForSamples {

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

	/** Offsets (px) of the centre of the checkbox from the centre of its label, for every option of the open drop-down. */
	private static final String CHECKBOX_LABEL_OFFSETS = """
			const dropdown = arguments[0];
			return [...dropdown.querySelectorAll('li')].map(li => {
				const c = li.querySelector('span[class*="checkboxIcon"]').getBoundingClientRect();
				const l = li.querySelector('span[data-test-field-multipleselect-item]').getBoundingClientRect();
				return (c.top + c.height / 2) - (l.top + l.height / 2);
			});
			""";

	@Test
	@DisplayName("The checkbox of an option of a MultipleSelect drop-down is aligned with its label")
	@Description("The drop-down of a MultipleSelect field in a list row is opened. The centre of the checkbox of every option "
			+ "must be on the same line as the centre of its label (the difference is at most 2 px). Before the fix the "
			+ "checkbox stood 3.5 px higher than the label.")
	@SneakyThrows
	public void multipleSelectCheckboxAlignedWithLabel() {
		//CXBOX-909
		var list = PlatformApp.screen("MultipleSelect basic")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		var field = row.multipleSelect("Custom Field");
		field.element().click();
		var dropdown = $$("div[class^='ant-select-dropdown MultipleSelectField__dropDownMenu']").findBy(visible);
		var shotsDir = System.getProperty("cxbox.shots.dir");
		if (shotsDir != null) {
			javax.imageio.ImageIO.write(dropdown.screenshotAsImage(), "png", new File(shotsDir, System.getProperty("cxbox.shot.name", "CXBOX-909.png")));
		}
		List<Number> offsets = Selenide.executeJavaScript(CHECKBOX_LABEL_OFFSETS, dropdown);
		assertThat(offsets).isNotEmpty();
		assertThat(offsets).allSatisfy(offset -> assertThat(Math.abs(offset.doubleValue())).isLessThanOrEqualTo(2.0));
	}

	/**
	 * The screen of the CXBOX-640 sample: its first row holds the value {@value #LEGACY_VALUE},
	 * which is absent from the field meta {@code values} (it is only in {@code allValues}, together with its icon).
	 */
	private static final String SCREEN_640 = "Dictionary value missing from values";

	private static final int LEGACY_ROW = 0;

	private static final String LEGACY_VALUE = "Reference";

	/** The icon of the legacy value in {@code allValues}: an antd icon, rendered as {@code i.anticon.anticon-paper-clip}. */
	private static final String LEGACY_ICON = ".anticon-paper-clip";

	/** The release of the release notes where the pictures of the ticket go (taken with -DdocShots=<docs of cxbox-doc>). */
	private static final String RELEASE_640 = "new/v3.0.3";

	/** after: the code with the fix; before: the same test on the code without it (-DdocShotKind=before). */
	private static final String SHOT_KIND_640 = System.getProperty("docShotKind", "after");

	@Test
	@DisplayName("Dictionary: a value absent from the meta values is displayed in the read and edit mode")
	@Description("The value of the row is in the database, but the field meta values do not contain it (e.g. it was excluded from the dictionary). The text of the value must be displayed in the list and in the form, in the read and in the edit mode.")
	public void dictionaryValueAbsentFromValuesIsDisplayed() {
		//CXBOX-640
		var view = PlatformApp.screen(SCREEN_640).view();
		var list = view.listInlineByName("myexample640list");
		var form = view.formByName("myexample640form");

		// read mode of the list
		list.rows().row(LEGACY_ROW)
				.dictionary("Document")
				.checkValue(value -> assertThat(value).contains(LEGACY_VALUE));

		// edit mode of the list and the form of the same row
		var row = list.rows().clickRow(LEGACY_ROW);
		row.dictionary("Document")
				.checkValue(value -> assertThat(value).contains(LEGACY_VALUE));
		form.dictionary("Document")
				.checkValue(value -> assertThat(value).contains(LEGACY_VALUE));
	}

	@Test
	@DisplayName("Dictionary: the icon of a value absent from the meta values is displayed as the icons of the other values")
	@Description("The value of the row is absent from the field meta values, but its icon is in allValues. The icon must be displayed the same way as for the values that are in values: in the read mode (also in the icon mode) and in the edit mode, the dropdown must not offer the absent value.")
	public void dictionaryIconOfValueAbsentFromValuesIsDisplayed() {
		//CXBOX-640
		var view = PlatformApp.screen(SCREEN_640).view();
		var list = view.listInlineByName("myexample640list");
		var form = view.formByName("myexample640form");

		list.rows().row(LEGACY_ROW).dictionary("Document").element().shouldBe(visible);
		try {
			// the picture is taken before the checks: on the code without the fix the first of them fails
			DocShots.png($("main"), RELEASE_640, "CXBOX-640-read-" + SHOT_KIND_640 + ".png", 1600, 1000);

			// read mode: the values that are in values have their icons, the absent one must have its icon too
			list.rows().row(LEGACY_ROW + 1).dictionary("Document").element().$(".anticon").shouldBe(visible);
			list.rows().row(LEGACY_ROW).dictionary("Document").element().$(LEGACY_ICON).shouldBe(visible);
			// icon mode of another list on the same data: only the icon is displayed
			$("[data-test-widget-name='myexample640listiconmode']")
					.$$("[data-test-field-value]")
					.get(LEGACY_ROW)
					.$(LEGACY_ICON)
					.shouldBe(visible);
		} finally {
			// the picture of the edit mode is taken even if a check of the read mode has failed
			list.rows().clickRow(LEGACY_ROW);
			DocShots.png($("main"), RELEASE_640, "CXBOX-640-edit-" + SHOT_KIND_640 + ".png", 1600, 1000);
		}

		// edit mode: the selected value is displayed with its icon in the list and in the form
		var row = list.rows().row(LEGACY_ROW);
		row.dictionary("Document").element().$(".ant-select-selection-selected-value " + LEGACY_ICON).shouldBe(visible);
		form.dictionary("Document").element().$(".ant-select-selection-selected-value " + LEGACY_ICON).shouldBe(visible);

		// the absent value is displayed, but it is not offered for a choice
		form.dictionary("Document").getOptions(); // opens the dropdown
		assertThat($$("li.ant-select-dropdown-menu-item").filter(visible).texts())
				.containsExactly("Policy", "Technical", "Legal");
	}

	@Test
	@DisplayName("Dictionary: icon mode shows only the icon when editing an excluded value")
	@Description("When the row is opened for editing in icon mode, the saved value appears "
			+ "as an icon without a text label.")
	public void dictionaryShowsOnlyIconForExcludedValueInEditMode() {
		//CXBOX-640
		var list = PlatformApp.screen(SCREEN_640).view().listInlineByName("myexample640listiconmode");
		var selectedValue = list.rows().clickRow(LEGACY_ROW)
				.dictionary("Document")
				.element()
				.$(".ant-select-selection-selected-value");

		selectedValue.$(LEGACY_ICON).shouldBe(visible);
		selectedValue.shouldNotHave(text(LEGACY_VALUE));
	}

	@Test
	@DisplayName("Dictionary: search excludes a saved value that is no longer available")
	@Description("The form displays the saved value. When a search matches only that excluded value, "
			+ "the dropdown shows the empty state.")
	public void dictionarySearchShowsEmptyStateForExcludedValue() {
		//CXBOX-640
		var view = PlatformApp.screen(SCREEN_640).view();
		view.listInlineByName("myexample640list").rows().clickRow(LEGACY_ROW);
		var document = view.formByName("myexample640form").dictionary("Document");
		document.checkValue(value -> assertThat(value).contains(LEGACY_VALUE));

		document.getOptions(); // Wait for the dropdown to open before typing.
		document.element().$("input").setValue("Ref");
		document.dropDownOption().$(".ant-empty").shouldBe(visible);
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
