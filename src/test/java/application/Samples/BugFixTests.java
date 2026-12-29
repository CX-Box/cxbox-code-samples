package application.Samples;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.HighlightOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import java.io.File;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import lombok.SneakyThrows;
import core.config.Constants;
import core.config.selenide.BrowserDevTools;
import core.element.PlatformApp;
import core.element.screen.view.PlatformView;
import core.element.widget.form.PlatformInlineFormWidget;
import core.element.widget.list.realization.inline.gh.PlatformGHWidgetInline;
import core.element.widget.list.realization.inline.gh.PlatformGHRowInline;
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
import org.openqa.selenium.Keys;

import java.time.LocalDate;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checking the functions for bug fix")
@Epic("Samples")
@Tag("Samples")
public class BugFixTests extends BaseTestForSamples {
	private static final String GROUPING_RECORD_ID = "data-test-widget-list-row-id";
	private static final String GROUPING_ROW_TYPE = "data-test-widget-list-row-type";
	private static final String GROUPING_INPUT_CELL = "[data-test-field-key='customField']";
	private static final String INLINE_INPUT = "input:not([disabled])";

	@Test
	@DisplayName("Inline editing switches to another GroupingHierarchy widget for the same record")
	@Description("Editing a record in the Text widget does not block editing that record in the DateTime widget on the same view.")
	void groupingHierarchySwitchesEditorForSameRecord() {
		//CXBOX-683
		var view = PlatformApp.screen("GroupingHierarchy (GH) widget basic")
				.secondLevelView("GroupingHierarchy (GH) widget all fields");
		var textWidget = view.groupingHierarchyInlineByName("myexample3202ghtext").expandAll();
		var dateWidget = view.groupingHierarchyInlineByName("myexample3202ghdatetime").expandAll();
		var textRow = textWidget.element().$("tr[data-test-widget-list-row-type='GroupingRow']").shouldBe(visible);
		var recordId = textRow.getAttribute("data-test-widget-list-row-id");
		var textCell = textRow.$("[data-test-field-key='customFieldText']");
		var textEditor = textCell.$("textarea:not([disabled])");
		textCell.scrollIntoView("{block: 'center'}").click();
		textEditor.shouldBe(visible);

		var dateRow = dateWidget.element().$("tr[data-test-widget-list-row-id='" + recordId + "']");
		var dateCell = dateRow.$("[data-test-field-key='customFieldDateTime']");
		dateCell.scrollIntoView("{block: 'center'}").click();
		try {
			dateCell.$("input:not([disabled])").shouldBe(visible);
		} finally {
			dateCell.scrollIntoView("{block: 'center', inline: 'nearest'}");
			Selenide.screenshot("CXBOX-683-date-editor");
		}
		textEditor.shouldNotBe(visible);
	}

	@Test
	@DisplayName("The same record can switch editors between Hierarchy and Table modes in both directions")
	@Description("One GroupingHierarchy widget shows the record in a group and the other shows it in a flat table.")
	void groupingHierarchySwitchesEditorAcrossDisplayModes() {
		//CXBOX-683
		var view = PlatformApp.screen("GroupingHierarchy (GH) widget basic")
				.secondLevelView("GroupingHierarchy (GH) widget all fields");
		var hierarchy = view.groupingHierarchyInlineByName("myexample3202ghtext").expandAll();
		var table = view.groupingHierarchyInlineByName("myexample3202ghdatetime");
		selectGroupingTableMode(table);
		var hierarchyRow = hierarchy.element().$("tr[" + GROUPING_ROW_TYPE + "='GroupingRow']").shouldBe(visible);
		var tableRow = groupingRow(table, hierarchyRow.getAttribute(GROUPING_RECORD_ID))
				.shouldHave(attribute(GROUPING_ROW_TYPE, "Row"));
		var textCell = hierarchyRow.$("[data-test-field-key='customFieldText']");
		var dateCell = tableRow.$("[data-test-field-key='customFieldDateTime']");

		clickGroupingCell(textCell);
		textCell.$("textarea").shouldBe(visible);
		clickGroupingCell(dateCell);
		dateCell.$(INLINE_INPUT).shouldBe(visible);
		textCell.$("textarea").shouldNotBe(visible);
		clickGroupingCell(textCell);
		textCell.$("textarea").shouldBe(visible);
		dateCell.$(INLINE_INPUT).shouldNotBe(visible);
	}

	@Test
	@DisplayName("A repeated click keeps the draft and switching widgets saves it once")
	@Description("With the same record in two widgets, only the switch to the second widget autosaves the draft. The saved value survives reload.")
	void groupingHierarchyAutosavesOnceWhenSwitchingWidgets() {
		//CXBOX-683
		var view = basicGroupingHierarchyView();
		var first = view.groupingHierarchyInlineByName("myexample3121gh");
		var second = view.groupingHierarchyInlineByName("myexample3121ghtwocolumn");
		selectGroupingTableMode(first);
		selectGroupingTableMode(second);
		var firstRow = first.rows().row(0);
		var recordId = firstRow.element().getAttribute(GROUPING_RECORD_ID);
		var firstCell = groupingRow(first, recordId).$(GROUPING_INPUT_CELL);
		var secondCell = groupingRow(second, recordId).$(GROUPING_INPUT_CELL);
		var original = firstCell.shouldBe(visible).getText();
		var updated = original + " - CXBOX-683";

		clickGroupingCell(firstCell);
		BrowserDevTools.clearNetworkLog();
		try {
			firstRow.input("customField").setValue(updated);
			firstRow.element().click(ClickOptions.usingJavaScript());
			firstCell.$(INLINE_INPUT).shouldBe(visible).shouldHave(exactValue(updated));
			assertThat(groupingSaveRequests(recordId)).as("saves after clicking the active row").isZero();

			clickGroupingCell(secondCell);
			secondCell.$(INLINE_INPUT).shouldBe(visible).shouldHave(exactValue(updated));
			firstCell.$(INLINE_INPUT).shouldNotBe(visible);
			assertThat(groupingSaveRequests(recordId)).as("saves after switching widgets").isEqualTo(1);

			Selenide.refresh();
			selectGroupingTableMode(second);
			secondCell.shouldHave(exactText(updated));
		} finally {
			if (groupingSaveRequests(recordId) > 0) {
				restoreGroupingInput(first, recordId, original);
			}
		}
	}

	@Test
	@DisplayName("A failed autosave keeps the editor in the first widget until the field is corrected")
	@Description("Switching widgets for the same record validates a required field before transferring inline editing.")
	void groupingHierarchyKeepsEditorAfterAutosaveValidationFailure() {
		//CXBOX-683
		var view = basicGroupingHierarchyView();
		var first = view.groupingHierarchyInlineByName("myexample3121gh");
		var second = view.groupingHierarchyInlineByName("myexample3121ghtwocolumn");
		selectGroupingTableMode(first);
		selectGroupingTableMode(second);
		var firstRow = first.rows().row(0);
		var recordId = firstRow.element().getAttribute(GROUPING_RECORD_ID);
		var firstCell = groupingRow(first, recordId).$(GROUPING_INPUT_CELL);
		var secondCell = groupingRow(second, recordId).$(GROUPING_INPUT_CELL);
		var original = firstCell.shouldBe(visible).getText();

		clickGroupingCell(firstCell);
		var field = firstRow.input("customField");
		firstCell.$(INLINE_INPUT).shouldBe(visible).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, Keys.TAB);
		clickGroupingCell(secondCell);
		field.checkRequired(message -> assertThat(message).isEqualTo(Constants.RequiredMessage));
		firstCell.$(INLINE_INPUT).shouldBe(visible).shouldHave(exactValue(""));
		secondCell.$(INLINE_INPUT).shouldNotBe(visible);

		field.setValue(original);
		clickGroupingCell(secondCell);
		secondCell.$(INLINE_INPUT).shouldBe(visible).shouldHave(exactValue(original));
		firstCell.$(INLINE_INPUT).shouldNotBe(visible);
	}

	@Test
	@DisplayName("A different record in the same widget becomes the only editable row")
	@Description("The same widget name does not block a selection change when the record ID is different.")
	void groupingHierarchySwitchesEditorBetweenRecordsInOneWidget() {
		//CXBOX-683
		var widget = basicGroupingHierarchyView().groupingHierarchyInlineByName("myexample3121gh");
		selectGroupingTableMode(widget);
		var firstRow = widget.rows().row(0).element().shouldBe(visible);
		var secondRow = widget.rows().row(1).element().shouldBe(visible);
		assertThat(secondRow.getAttribute(GROUPING_RECORD_ID)).isNotEqualTo(firstRow.getAttribute(GROUPING_RECORD_ID));
		var firstCell = firstRow.$(GROUPING_INPUT_CELL);
		var secondCell = secondRow.$(GROUPING_INPUT_CELL);

		clickGroupingCell(firstCell);
		firstCell.$(INLINE_INPUT).shouldBe(visible);
		clickGroupingCell(secondCell);
		secondCell.$(INLINE_INPUT).shouldBe(visible);
		firstCell.$(INLINE_INPUT).shouldNotBe(visible);
	}

	@Test
	@DisplayName("An unchecked Checkbox group can be expanded and edited")
	void groupingHierarchyExpandsUncheckedCheckbox() {
		//CXBOX-683
		checkGroupingValueCanExpand("myexample3202ghcheckbox", "customFieldCheckbox", false,
				row -> row.checkBox("Custom Field Checkbox").getValue(),
				(row, value) -> row.checkBox("Custom Field Checkbox").setValue(value));
	}

	@Test
	@DisplayName("A Number group with zero can be expanded and edited")
	void groupingHierarchyExpandsZeroNumber() {
		//CXBOX-683
		checkGroupingValueCanExpand("myexample3202ghnumber", "customFieldNumber", BigDecimal.ZERO,
				row -> row.number("Custom Field Number").getValue(),
				(row, value) -> row.number("Custom Field Number").setValue(value));
	}

	@Test
	@DisplayName("An Input column configured for grouping stays in table mode")
	void groupingHierarchyKeepsUnsupportedFieldsUngrouped() {
		//CXBOX-683
		var widget = PlatformApp.screen("GroupingHierarchy (GH) widget basic")
				.secondLevelView("GroupingHierarchy (GH) widget all fields")
				.groupingHierarchyInlineByName("myexample3202ghinput");

		widget.element().$$("tr[" + GROUPING_ROW_TYPE + "='Row']").filterBy(visible).shouldHave(size(2));
		widget.element().$$("tr[" + GROUPING_ROW_TYPE + "='GroupingRow']").shouldHave(size(0));
		widget.element().$("i[aria-label='icon: setting']").shouldNotBe(visible);
	}

	private static <V> void checkGroupingValueCanExpand(String widgetName, String fieldKey, V value,
			Function<PlatformGHRowInline, V> readValue, BiConsumer<PlatformGHRowInline, V> editValue) {
		var view = PlatformApp.screen("GroupingHierarchy (GH) widget basic")
				.secondLevelView("GroupingHierarchy (GH) widget all fields");
		var widget = view.groupingHierarchyInlineByName(widgetName);
		selectGroupingTableMode(widget);
		var first = widget.rows().row(0);
		var second = widget.rows().row(1);
		var restoreFirst = readValue.apply(first);
		var restoreSecond = readValue.apply(second);
		var records = widget.element().$$("tr[" + GROUPING_ROW_TYPE + "='Row']").filterBy(visible);

		try {
			saveGroupingValue(first, value, readValue, editValue);
			saveGroupingValue(second, value, readValue, editValue);
			widget.element().$("i[aria-label='icon: setting']").scrollIntoView("{block: 'center', inline: 'nearest'}")
					.click(ClickOptions.usingJavaScript());
			$$("[data-test-grouping-mode='hierarchy']").findBy(visible).click(ClickOptions.usingJavaScript());

			var group = widget.element().$$("tr[" + GROUPING_ROW_TYPE + "='GroupingRow']").filterBy(visible)
					.shouldHave(size(1)).first();
			var groupCell = group.$("[data-test-field-key='" + fieldKey + "']");
			groupCell.scrollIntoView("{block: 'center', inline: 'nearest'}");
			try {
				var toggle = groupCell.$("[class*='parentExpandIcon']").shouldBe(visible);
				if (toggle.$("i[aria-label='icon: down']").isDisplayed()) {
					toggle.click(ClickOptions.usingJavaScript());
				}
				records.shouldHave(size(0));
				toggle.click(ClickOptions.usingJavaScript());
				records.shouldHave(size(1));
				Selenide.screenshot("CXBOX-683-expanded-" + fieldKey);
				clickGroupingCell(records.first().$(GROUPING_INPUT_CELL));
				records.first().$(GROUPING_INPUT_CELL).$(INLINE_INPUT).shouldBe(visible);
			} finally {
				Selenide.screenshot("CXBOX-683-expand-" + fieldKey);
			}
		} finally {
			if (!Objects.equals(restoreFirst, value) || !Objects.equals(restoreSecond, value)) {
				Selenide.refresh();
				selectGroupingTableMode(widget);
				saveGroupingValue(first, restoreFirst, readValue, editValue);
				saveGroupingValue(second, restoreSecond, readValue, editValue);
			}
		}
	}

	private static <V> void saveGroupingValue(PlatformGHRowInline row, V value,
			Function<PlatformGHRowInline, V> readValue, BiConsumer<PlatformGHRowInline, V> editValue) {
		if (Objects.equals(readValue.apply(row), value)) {
			return;
		}
		row.element().scrollIntoView("{block: 'center', inline: 'nearest'}");
		var edited = row.editRow();
		editValue.accept(edited, value);
		edited.burgerAction("Save").click();
		row.element().$(GROUPING_INPUT_CELL).$(INLINE_INPUT).shouldNotBe(visible);
	}

	private static PlatformView basicGroupingHierarchyView() {
		return PlatformApp.screen("GroupingHierarchy (GH) widget basic")
				.secondLevelView("GroupingHierarchy (GH) widget basic");
	}

	private static SelenideElement groupingRow(PlatformGHWidgetInline widget, String recordId) {
		return widget.element().$("tr[" + GROUPING_RECORD_ID + "='" + recordId + "']").shouldBe(visible);
	}

	private static void selectGroupingTableMode(PlatformGHWidgetInline widget) {
		widget.element().$("i[aria-label='icon: setting']").scrollIntoView("{block: 'center', inline: 'nearest'}");
		widget.settings().select("Table");
	}

	private static void clickGroupingCell(SelenideElement cell) {
		cell.scrollIntoView("{block: 'center', inline: 'nearest'}").click();
	}

	private static long groupingSaveRequests(String recordId) {
		return BrowserDevTools.networkRequests().stream()
				.filter(request -> request.method().equals("PUT"))
				.filter(request -> URI.create(request.url()).getPath().endsWith("/data/myexample3121/myexample3121/" + recordId))
				.count();
	}

	private static void restoreGroupingInput(PlatformGHWidgetInline widget, String recordId, String original) {
		Selenide.refresh();
		selectGroupingTableMode(widget);
		var cell = groupingRow(widget, recordId).$(GROUPING_INPUT_CELL);
		if (!cell.getText().equals(original)) {
			clickGroupingCell(cell);
			cell.$(INLINE_INPUT).shouldBe(visible).sendKeys(Keys.chord(Keys.CONTROL, "a"), original, Keys.TAB);
			var otherRow = widget.element().$("tr[" + GROUPING_RECORD_ID + "]:not([" + GROUPING_RECORD_ID + "='" + recordId + "'])");
			clickGroupingCell(otherRow.$(GROUPING_INPUT_CELL));
			cell.shouldHave(exactText(original));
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
