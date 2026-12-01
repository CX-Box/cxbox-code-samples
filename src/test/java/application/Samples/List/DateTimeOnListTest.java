package application.Samples.List;

import application.common.Text;
import application.config.BaseTestForSamples;
import application.custom.Position;
import core.config.Constants;
import core.element.PlatformApp;
import core.util.DocShots;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static io.qameta.allure.SeverityLevel.MINOR;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("List. Checking the basic functions for the DateTime in the widget List")
@Epic("Samples")
@Tag("Samples")
@Tag("List")
@Feature(DateTimeOnListTest.ARTICLE)
public class DateTimeOnListTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/fields/field/dateTime";

	private final static DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

	@Test
	@Tag("Positive")
	@DisplayName("Test for getting the Placeholder value")
	@Description("The test gets the value from the placeholder attribute and returns it in String format")
	void placeholder() {
		var list = PlatformApp.screen("Datetime placeholder")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().row(0);
		row.editRow()
				.dateTime("custom Field")
				.checkPlaceholder(pl -> assertThat(pl).isEqualTo("29.05.2023 11:25"));
		DocShots.png(list.element(), ARTICLE, "img_plchldr_list.png", 1600, 1000);
	}

	@Test
	@Tag("Positive")
	@DisplayName("Test for getting the Placeholder value of a read-only field")
	@Description("The placeholder is shown for a field that is not enabled in the meta as well")
	void placeholderReadOnly() {
		var list = PlatformApp.screen("Datetime placeholder")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().row(0);
		row.editRow()
				.dateTime("custom Field RO")
				.checkPlaceholder(pl -> assertThat(pl).isEqualTo("29.05.2023 11:25"));
	}

	@Test
	@Tag("Positive")
	@DisplayName("A test to get the field color value in Hex format")
	@Description("The test gets the value from the style attribute in RGB format, and then converts it to Hex format")
	void color() {
		var list = PlatformApp.screen("Datetime color")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().row(0);
		row.dateTime("custom Field")
				.checkColor(color -> assertThat(color).isEqualTo("#EDA6A6"));
	}

	@Test
	@Tag("Positive")
	@DisplayName("A test to check the field for \"Read-only\"")
	@Description("The test checks for the disabled attribute.")
	void readonly() {
		var list = PlatformApp.screen("Datetime readonly")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		row.dateTime("custom Field")
				.checkReadOnly(ro -> assertThat(ro).isTrue());
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("A test for setting a value in a field")
	@Description("The test sets the value in the field, and then checks the value in the field with what should be set.")
	void edit() {
		LocalDateTime dateTime = LocalDateTime.of(220, 10, 10, 10, 10);
		var list = PlatformApp.screen("Datetime basic")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		row.dateTime("custom Field")
				.setValue(dateTime)
				.checkValue(val -> assertThat(val).isEqualTo(dateTime));
	}

	@Test
	@Severity(MINOR)
	@Tag("Negative")
	@DisplayName("Filtering test")
	@Description("Filtering by the specified column.")
	void filtration() {
		LocalDateTime dateTime = LocalDateTime.of(2025, 5, 1, 23, 59);
		var list = PlatformApp.screen("Datetime filtration")
				.secondLevelView("List")
				.listInline("List title");
		list.headers().filter(fb -> fb.dateTimeFromTo("custom Field", null, dateTime));
		var actualData = list.rows().streamCurrentPage()
				.map(r -> r.dateTime("custom Field").getValue())
				.collect(Collectors.toList());
		var expectedValues = Stream.of("15.05.2023 08:50", "15.05.2024 05:05")
				.map(str -> LocalDateTime.parse(str, FORMATTER))
				.collect(Collectors.toList());
		assertThat(actualData).isEqualTo(expectedValues);

	}

	@Test
	@Severity(MINOR)
	@Tag("Positive")
	@DisplayName("Range filter: the copy button fills the second field")
	@Description("CXBOX-903. The value of the first field of the range filter is copied into the second one by the > button.")
	void filtrationByRangeCopyButton() {
		//CXBOX-903
		LocalDateTime from = LocalDateTime.of(2023, 5, 15, 0, 0);
		LocalDateTime expected = LocalDateTime.of(2023, 5, 15, 8, 50);
		var list = PlatformApp.screen("Datetime filtration")
				.secondLevelView("List")
				.listInline("List title");
		DocShots.gif(ARTICLE, "dateTimeFilterByRange.gif", 1280, 760, DocShots.Frame.WITH_SIDEBAR);
		list.headers().filter(fb -> fb.dateTimeFromToCopy("custom Field", from));
		assertThat(list.rows().row(0).dateTime("custom Field").getValue()).isEqualTo(expected);
		DocShots.stop();
	}

	@Test
	@Tag("Positive")
	@DisplayName("The DrillDown test")
	@Description("Checking the url before the transition and after the transition/click on a special element")
	void drillDown() {
		var list = PlatformApp.screen("Datetime drilldown")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().row(0);
		row.dateTime("custom Field")
				.drilldown(url -> assertThat(url).contains("/screen/DateTimeDrilldown/view/DateTimeDrilldownform/dateTimeDrilldown"));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("Business Exception Validation Test")
	@Description("The test sets the value in the field. After approval, the popup window, the title, the text in it, and the buttons are validated.")
	void businessException() {
		LocalDateTime dateTime = LocalDateTime.of(1999, 4, 7, 17, 35);
		var list = PlatformApp.screen("Datetime validation business exception")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		list.expectErrorPopup(() -> row.dateTime("custom Field").setValue(dateTime))
				.checkTitleAndMessage(
						title -> assertThat(title).isEqualTo(Constants.ErrorPopup.TITLE),
						message -> assertThat(message).isEqualTo(Constants.MoreThatCurrentDate))
				.close();
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("Run-time exception validation test")
	@Description("The test sets the value in the field. After approval, the popup window, the title, the text in it, and the buttons are validated.")
	void runtimeException() {
		var list = PlatformApp.screen("Datetime validation runtime exception")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		list.expectErrorPopup(() -> row.dateTime("custom Field").clear())
				.checkTitleAndMessage(
						title -> assertThat(title).isEqualTo(Constants.ErrorPopup.TITLE),
						message -> assertThat(message).isEqualTo(Constants.SystemError))
				.close();
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Confirmation Popup Validation Test")
	@Description("The test sets the value in the field. After approval, by clicking on the save button, the popup window, the title, the text in it, and the buttons are validated.")
	void confirm() {
		LocalDateTime dateTime = LocalDateTime.of(1999, 4, 7, 17, 35);
		var list = PlatformApp.screen("Datetime validation confirm")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		row.dateTime("custom Field").setValue(dateTime);
		row.burgerAction("save").click();
		list.confirmPopup()
				.checkTitleAndMessage(
						title -> assertThat(title).isEqualTo(Constants.ConfirmPopup.TITLE),
						message -> assertThat(message).isEqualTo(Constants.SaveValue))
				.clickOk();
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("Required Message validation test for one field")
	@Description("The test sets the value with the wrong data type in the field. After approval, it checks the text under the field, which informs about the correctness of the type of data entered.")
	void fieldLevelValidationAnnotation() {
		LocalDateTime dateTime = LocalDateTime.of(1999, 4, 7, 17, 35);
		var list = PlatformApp.screen("Datetime validation field level annotation")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		row.dateTime("Custom Field").setValue(dateTime);
		row.burgerAction("Save").click();
		list.rows().row(0)
				.dateTime("Custom Field")
				.checkRequired(message -> assertThat(message).isEqualTo(Constants.MoreThatCurrentDate));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("Required Message validation test for multiple fields")
	@Description("The test sets a value with the wrong data type in several fields for different widgets. After approval, it checks the text under the field, which informs about the correctness of the type of data entered")
	void fieldLevelValidation() {
		LocalDateTime dateTime = LocalDateTime.of(1999, 4, 7, 17, 35);
		var list = PlatformApp.screen("Datetime validation field level dynamic")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		var customField = row.dateTime("Custom Field");
		var customFieldAdditional = row.dateTime("Custom Field Additional");
		customField.setValue(dateTime);
		customFieldAdditional.setValue(dateTime);
		row.burgerAction("Save").click();
		customField.checkRequired(rm -> assertThat(rm).isEqualTo(Text.textMoreThatCurrentDate("customField")));
		customFieldAdditional.checkRequired(rm -> assertThat(rm).isEqualTo(Text.textMoreThatCurrentDate("customFieldAdditional")));
	}

	@Test
	@Severity(MINOR)
	@Tag("Negative")
	@DisplayName("Sorting test")
	@Description("Sorting by the specified column.")
	void sorting() {
		List<LocalDateTime> expectedValue = Stream.of("15.06.2025 06:05",
						"15.05.2023 08:50",
						"15.05.2024 05:05",
						"15.05.2025 09:05",
						"14.05.2025 06:17",
						"15.05.2025 06:50",
						"15.05.2025 09:20",
						"15.05.2025 08:53",
						"15.05.2025 08:50")
				.map(str -> LocalDateTime.parse(str, FORMATTER))
				.collect(Collectors.toList());
		var list = PlatformApp.screen("Datetime sorting")
				.secondLevelView("List")
				.listInline("List title");
		var headers = list.headers();
		var actualData = list.rows().streamAllPages()
				.map(r -> r.dateTime("custom Field").getValue())
				.collect(Collectors.toList());
		assertThat(actualData).isEqualTo(expectedValue);

		headers.sort(sb -> sb.sort("custom Field"));
		expectedValue.sort(Comparator.reverseOrder());
		assertThat(list.rows().streamAllPages()
				.map(r -> r.dateTime("custom Field").getValue())
				.collect(Collectors.toList())).isEqualTo(expectedValue);

		headers.sort(sb -> sb.sort("custom Field"));
		expectedValue.sort(Comparator.naturalOrder());
		assertThat(list.rows().streamAllPages()
				.map(r -> r.dateTime("custom Field").getValue())
				.collect(Collectors.toList())).isEqualTo(expectedValue);
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("Required Message text Verification field test")
	@Description("The test clears the field and clicks the Save button. Then validates the message that the field is required.")
	void required() {
		var list = PlatformApp.screen("Datetime required")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		row.dateTime("custom Field").clear();
		row.burgerAction("Save").click();
		list.rows().row(0)
				.dateTime("custom Field")
				.checkRequired(rm -> assertThat(rm).isEqualTo(Constants.RequiredMessage));
	}

	@Test
	void position() {
		assertTrue(Position.checkPosition(302, 94, PlatformApp.screen("Datetime basic").secondLevelView("List").listInline("List title").element()));
	}
}
