package application.Samples.Feature.preAction;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import core.element.PlatformApp;
import core.element.widget.form.PlatformFormWidget;
import core.element.widget.list.realization.inline.list.PlatformListWidgetInline;
import core.util.DocShots;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.$$;
import static io.qameta.allure.SeverityLevel.NORMAL;
import static org.assertj.core.api.Assertions.assertThat;

//CXBOX-502
@DisplayName("Actions. preAction of the BC and RECORD actions")
@Epic("Samples")
@Tag("Samples")
@Tag("Action")
@Tag("PreAction")
public class PreActionTest extends BaseTestForSamples {

	private static final String SCREEN = "PreAction";

	private static final String ARTICLE = "widget/type/property/actions/preaction";

	private static final int WIDTH = 1280;

	private static final int HEIGHT = 800;

	private static final int PADDING = 24;

	private PlatformFormWidget form() {
		return PlatformApp.screen(SCREEN).secondLevelView("Form").form("Form title");
	}

	/** The white card of the visible popup, without the page behind it */
	private static SelenideElement modalContent() {
		return $$(".ant-modal-content").filterBy(Condition.visible).last().shouldBe(Condition.visible);
	}

	/** The window of PreAction.info and PreAction.error: it has no test marks, only the ant classes */
	private static SelenideElement messagePopup() {
		return $$(".ant-modal-confirm").filterBy(Condition.visible).last().shouldBe(Condition.visible);
	}

	private PlatformListWidgetInline list() {
		return PlatformApp.screen(SCREEN).secondLevelView("List").listInline("List");
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("CONFIRMATION of the RECORD action")
	@Description("The action of the scope RECORD asks the user to confirm with its own title, text and buttons")
	void confirmRecord() {
		var form = form();
		form.actions().click("Approve");
		var popup = form.confirmPopup();
		popup.checkTitleAndMessage(
						title -> assertThat(title).isEqualTo("Approve this request?"),
						message -> assertThat(message).isEqualTo("The status will change to Approved."))
				.checkOkText(text -> assertThat(text).isEqualTo("Approve"))
				.checkCancelText(text -> assertThat(text).isEqualTo("Not now"));
		DocShots.png(modalContent(), ARTICLE, "confirmation-record.png", WIDTH, HEIGHT, PADDING);
		popup.clickCancel();
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("CONFIRMATION of the BC action")
	@Description("The action of the scope BC asks the user to confirm with its own title, text and buttons")
	void confirmBc() {
		var list = list();
		list.actions().click("Approve all");
		var popup = list.confirmPopup();
		popup.checkTitleAndMessage(
						title -> assertThat(title).isEqualTo("Approve all requests?"),
						message -> assertThat(message).isEqualTo("Every request will get the status Approved."))
				.checkOkText(text -> assertThat(text).isEqualTo("Approve all"))
				.checkCancelText(text -> assertThat(text).isEqualTo("Not now"));
		DocShots.png(modalContent(), ARTICLE, "confirmation-bc.png", WIDTH, HEIGHT, PADDING);
		popup.clickCancel();
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("INFORMATION of the RECORD action")
	@Description("The action of the scope RECORD tells the user that the operation has started and goes on after Ok")
	void infoRecord() {
		var form = form();
		form.actions().click("Notify");
		var popup = messagePopup();
		assertThat(popup.$(".ant-modal-confirm-content").getText()).isEqualTo("The assignee of this request is being notified");
		DocShots.png(modalContent(), ARTICLE, "information-record.png", WIDTH, HEIGHT, PADDING);
		$$(".ant-modal-confirm-btns button").filterBy(Condition.visible).last().click();
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("INFORMATION of the BC action")
	@Description("The action of the scope BC tells the user that the operation has started and goes on after Ok")
	void infoBc() {
		var list = list();
		list.actions().click("Notify all");
		var popup = messagePopup();
		assertThat(popup.$(".ant-modal-confirm-content").getText())
				.isEqualTo("Assignees of all requests are being notified, this can take a few seconds");
		DocShots.png(modalContent(), ARTICLE, "information-bc.png", WIDTH, HEIGHT, PADDING);
		$$(".ant-modal-confirm-btns button").filterBy(Condition.visible).last().click();
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("ERROR of the RECORD action")
	@Description("The action of the scope RECORD shows why it cannot be performed and does not run")
	void errorRecord() {
		var form = form();
		form.actions().click("Remove");
		var popup = messagePopup();
		assertThat(popup.$(".ant-modal-confirm-content").getText()).isEqualTo("An approved request cannot be removed");
		DocShots.png(modalContent(), ARTICLE, "error-record.png", WIDTH, HEIGHT, PADDING);
		$$(".ant-modal-confirm-btns button").filterBy(Condition.visible).last().click();
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("ERROR of the BC action")
	@Description("The action of the scope BC shows why it cannot be performed and does not run")
	void errorBc() {
		var list = list();
		list.actions().click("Remove all");
		var popup = messagePopup();
		assertThat(popup.$(".ant-modal-confirm-content").getText())
				.isEqualTo("Requests cannot be removed while approved requests exist");
		DocShots.png(modalContent(), ARTICLE, "error-bc.png", WIDTH, HEIGHT, PADDING);
		$$(".ant-modal-confirm-btns button").filterBy(Condition.visible).last().click();
		// the action did not run: the records are still in the list
		assertThat(list.rows().streamCurrentPage().count()).isEqualTo(3);
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("confirmWithWidget of the RECORD action")
	@Description("The action of the scope RECORD, not a mass one, shows the FormPopup widget before it runs")
	void confirmWithWidgetRecord() {
		var form = form();
		var popup = form.actions().click("Review and approve").confirmWithWidgetPopup();
		popup.checkTitle(title -> assertThat(title).isEqualTo("Review the request before approving"))
				.checkOkText(text -> assertThat(text).isEqualTo("Approve"))
				.checkCancelText(text -> assertThat(text).isEqualTo("Cancel"));
		DocShots.png(modalContent(), ARTICLE, "confirmwithwidget-record.png", WIDTH, HEIGHT, PADDING);
		popup.clickCancel();
	}

	@Test
	@Severity(NORMAL)
	@Tag("Positive")
	@DisplayName("confirmWithWidget of the BC action")
	@Description("The action of the scope BC shows the FormPopup widget before it runs")
	void confirmWithWidgetBc() {
		var list = list();
		var popup = list.actions().click("Review and approve all").confirmWithWidgetPopup();
		popup.checkTitle(title -> assertThat(title).isEqualTo("Review before approving all requests"))
				.checkOkText(text -> assertThat(text).isEqualTo("Approve all"))
				.checkCancelText(text -> assertThat(text).isEqualTo("Cancel"));
		DocShots.png(modalContent(), ARTICLE, "confirmwithwidget-bc.png", WIDTH, HEIGHT, PADDING);
		popup.clickCancel();
	}

}
