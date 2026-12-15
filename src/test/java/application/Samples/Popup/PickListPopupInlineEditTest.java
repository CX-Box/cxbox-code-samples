package application.Samples.Popup;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.Condition;
import core.element.PlatformApp;
import core.util.DocShots;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * PickListPopup, edit inline: the pencil of a popup row ({@code options.edit.style = "inline"}) turns the cells of the row
 * into inputs, Save stores them. A click on the row itself still picks the value.
 */
@DisplayName("PickListPopup. Edit inline")
@Epic("Samples")
@Feature(PickListPopupInlineEditTest.ARTICLE)
@Tag("Samples")
public class PickListPopupInlineEditTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/type/picklistpopup";

	private static final String FIELD = "Custom Field";

	private static final String PENCIL = "i[aria-label='icon: edit']";

	//CXBOX-777
	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Edit inline by the pencil")
	@Description("The pencil of the popup row makes its cells editable; the changed value is saved and shown, the row is not picked.")
	void editInlineByPencil() {
		var screen = PlatformApp.screen("PickListPopup widget action");
		screen.secondLevelView("Edit");
		var page = screen.thirdLevelView("Inline-Pencil")
				.checkUrl(url -> assertThat(url).contains("#/screen/myexample3092/view/myexample3092listinlineedit"))
				.listByName("myexample3092listinline");
		var popup = page.rows().clickRow(0).pickList("Custom Field PickList").openListPopup();
		var list = popup.list();
		DocShots.gif(ARTICLE, "edit_inline.gif", 1200, 760, DocShots.Frame.WITH_SIDEBAR);
		var row = list.rows().row(0);
		row.element().$(PENCIL).click();
		row.setIsEdit(true);
		String original = row.input(FIELD).getValue();
		String value = "Popup inline edited " + System.currentTimeMillis() % 100000;
		row.input(FIELD).setValue(value);
		row.burgerAction("Save").click();
		list.getExpectations().getWaitAllElements(list.element());
		DocShots.stop();
		assertThat(list.rows().element().texts()).as("the edited row is shown").anyMatch(text -> text.contains(value));
		list.element().shouldBe(Condition.visible);

		// the sample data is restored
		int index = indexOf(list, value);
		var restored = list.rows().row(index);
		restored.element().$(PENCIL).click();
		restored.setIsEdit(true);
		restored.input(FIELD).setValue(original);
		restored.burgerAction("Save").click();
		assertThat(list.rows().element().texts()).as("the original value is restored").anyMatch(text -> text.contains(original));
		popup.close();
	}

	private static int indexOf(core.element.widget.list.ListWidget<?, ?, ?> list, String value) {
		list.getExpectations().getWaitAllElements(list.element());
		var texts = list.rows().element().texts();
		for (int i = 0; i < texts.size(); i++) {
			if (texts.get(i).contains(value)) {
				return i;
			}
		}
		return -1;
	}

}
