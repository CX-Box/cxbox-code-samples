package application.Samples;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.HighlightOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import java.io.File;
import java.time.Duration;
import java.util.List;
import lombok.SneakyThrows;
import core.config.Constants;
import core.config.selenide.BrowserDevTools;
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

import static com.codeborne.selenide.Condition.exist;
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

	@Test
	@DisplayName("PickListPopup: spinner while the next page loads")
	@Description("The next page of the popup is requested with a slow network: the table of the popup shows the spinner until the page comes, as the List does")
	public void pickListPopupSpinnerOnPagination() {
		//CXBOX-1272
		var screen = PlatformApp.screen("Widget property Pagination");
		screen.secondLevelView("nextAndPreviousWithCount");
		var popup = screen.thirdLevelView("PickListPopup")
				.formByName("myexample3862forpicklistpopup")
				.pickList("Custom Field PickList")
				.openListPopup();
		checkSpinnerOnNextPage(popup.element(), "CXBOX-1272-picklist.png", false);
		popup.close();
	}

	@Test
	@DisplayName("AssocListPopup: spinner and locked pagination while the next page loads")
	@Description("The next page of the popup is requested with a slow network: the table of the popup shows the spinner and the pagination does not take clicks until the page comes, as in the List")
	public void assocListPopupSpinnerOnPagination() {
		//CXBOX-1272
		var screen = PlatformApp.screen("Widget property Pagination");
		screen.secondLevelView("nextAndPreviousWithCount");
		var popup = screen.thirdLevelView("AssocListPopup")
				.formByName("myexample3862forassoclistpopup")
				.multivalue("Custom Field Multivalue")
				.openPopup();
		checkSpinnerOnNextPage(popup.element(), "CXBOX-1272-assoc.png", true);
		popup.close();
	}

	@Test
	@DisplayName("Notifications: spinner and locked pagination while the next page loads")
	@Description("The action sends 6 notifications, more than a page of the window of the bell. The next page of the window is requested with a slow network: the table shows the spinner and the pagination does not take clicks until the page comes")
	public void notificationsSpinnerOnPagination() {
		//CXBOX-1272
		PlatformApp.screen("Notifications of the bell")
				.view()
				.formByName("myexample1272form")
				.actions()
				.click("Send notifications");
		// the toasts of the new notifications cover the bell: they are closed all at once, or close by themselves in 10 s
		$$("div.ant-notification-notice").shouldHave(CollectionCondition.sizeGreaterThan(0));
		SelenideElement closeAll = $("#custom-notifications-container button");
		if (closeAll.is(visible)) {
			closeAll.click();
		}
		$$("div.ant-notification-notice").shouldHave(CollectionCondition.size(0), Duration.ofSeconds(20));
		$("button:has(i.anticon-bell)").shouldBe(visible).click();
		SelenideElement window = $$("div.ant-modal-content").findBy(text("Mark as read")).shouldBe(visible);
		window.$$("table > tbody > tr").shouldHave(CollectionCondition.sizeGreaterThan(0));
		window.$(".ant-spin-spinning").shouldNot(exist, Duration.ofSeconds(30));
		SelenideElement pagination = window.$("[class*='Pagination__container']").shouldBe(visible);
		BrowserDevTools.delayNetwork(Duration.ofSeconds(5));
		try {
			pagination.$("i.anticon-right").click();
			pagination.$$("[class*='Pagination__active']").findBy(text("2")).should(exist);
			Selenide.sleep(500);
			DocShots.png(window, "new/v3.0.3", "CXBOX-1272-notifications.png", 1600, 1000);
			window.$(".ant-spin-spinning").should(exist, Duration.ofSeconds(2));
			assertThat(pagination.getCssValue("pointer-events")).isEqualTo("none");
		} finally {
			BrowserDevTools.delayNetwork(Duration.ZERO);
		}
		window.$(".ant-spin-spinning").shouldNot(exist, Duration.ofSeconds(30));
		assertThat(pagination.getCssValue("pointer-events")).isNotEqualTo("none");
		window.$("button.ant-modal-close").click();
	}

	/**
	 * Opens the second page with a slow network and checks the popup while the page is loading. The picture is taken before the checks:
	 * the folder of {@code -DdocShots} tells the pictures of the code with the fix and without it apart.
	 */
	private static void checkSpinnerOnNextPage(SelenideElement popup, String picture, boolean paginationInFooter) {
		popup.$$("table > tbody > tr").shouldHave(CollectionCondition.sizeGreaterThan(0));
		SelenideElement pagination = popup.$("div[data-test-widget-list-pagination='true']").shouldBe(visible);
		BrowserDevTools.delayNetwork(Duration.ofSeconds(5));
		try {
			pagination.$("li.ant-pagination-next").click();
			popup.$("li.ant-pagination-item-active[title='2']").should(exist);
			Selenide.sleep(500);
			DocShots.png(popup.$(".ant-modal-content"), "new/v3.0.3", picture, 1600, 1000);
			popup.$(".ant-spin-spinning").should(exist, Duration.ofSeconds(2));
			if (paginationInFooter) {
				assertThat(pagination.getCssValue("pointer-events")).isEqualTo("none");
			}
		} finally {
			BrowserDevTools.delayNetwork(Duration.ZERO);
		}
		popup.$(".ant-spin-spinning").shouldNot(exist, Duration.ofSeconds(30));
		if (paginationInFooter) {
			assertThat(pagination.getCssValue("pointer-events")).isNotEqualTo("none");
		}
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
