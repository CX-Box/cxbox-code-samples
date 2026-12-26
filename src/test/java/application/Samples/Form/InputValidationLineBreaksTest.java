package application.Samples.Form;

import application.config.BaseTestForSamples;
import core.element.PlatformApp;
import core.util.DocShots;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import org.demo.documentation.fields.input.validationannotation.MyExample980DTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Form. Checking line breaks in the field validation error text")
@Epic("application/Samples")
@Feature(InputValidationLineBreaksTest.ARTICLE)
@Tag("application/Samples")
@Tag("Form")
public class InputValidationLineBreaksTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/fields/field/input";

	private static final String RELEASE = "new/v3.0.3";

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("A validation message with line breaks is shown on several lines")
	@Description("The field has a validation message with manual line breaks (\\n). After Save the message is shown "
			+ "under the field with the line breaks kept, and not collapsed into a single paragraph")
	void validationMessageLineBreaks() {
		//CXBOX-980
		var form = PlatformApp.screen("Input validation field level annotation multiline")
				.secondLevelView("Form")
				.form("Form title");
		var input = form.input("Custom Field");
		input.setValue("123");
		form.actions().action("Save").click();
		DocShots.png(form.element(), RELEASE, "CXBOX-980-after.png", 1600, 1000, 16);
		input.checkRequired(message -> assertThat(message).isEqualTo(MyExample980DTO.VALIDATION_MESSAGE));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("A validation message with line breaks is kept in the list cell tooltip")
	@Description("The list cell field has a validation message with manual line breaks (\\n). After setting an invalid value "
			+ "and a failed Save, the message in the cell error tooltip is shown with the line breaks kept, "
			+ "and not collapsed into a single paragraph")
	void validationMessageLineBreaksInListTooltip() {
		//CXBOX-980
		var list = PlatformApp.screen("Input validation field level annotation multiline")
				.secondLevelView("List")
				.listInline("List title");
		var row = list.rows().clickRow(0);
		row.input("Custom Field").setValue("123");
		row.burgerAction("Save").click();
		list.rows().clickRow(0)
				.input("Custom Field")
				.checkRequired(message -> assertThat(message).isEqualTo(MyExample980DTO.VALIDATION_MESSAGE));
	}

}