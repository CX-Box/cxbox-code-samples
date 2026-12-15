package application.Samples.FieldProperty;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

import application.config.BaseTestForSamples;
import core.element.PlatformApp;
import core.util.DocShots;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

//CXBOX-1025
@DisplayName("Field property useGrouping")
@Epic("Samples")
@Feature(UseGroupingTest.ARTICLE)
@Tag("Samples")
@Tag("FieldProperty")
public class UseGroupingTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/fields/field/number";

	private static final int WIDTH = 1600;

	private static final int HEIGHT = 1000;

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("The useGrouping option in the List widget")
	@Description("With useGrouping: false the number is shown without the spaces between the groups of digits, the default keeps them")
	void list() {
		var list = PlatformApp.screen("Number digits").secondLevelView("List").listInline("List title");
		var number = list.rows().row(0).number("custom Field");
		assertThat(number.element().$(number.valueTag()).getText()).isNotEqualTo("123456,00");
		assertThat(number.getValue()).isEqualTo(new BigDecimal("123456.00"));
		DocShots.png(list.element(), "new/v3.0.3", "CXBOX-1025-before.png", WIDTH, HEIGHT);

		var withoutGrouping = PlatformApp.screen("Number digits").secondLevelView("List without grouping").listInline("List title");
		var numberWithoutGrouping = withoutGrouping.rows().row(0).number("custom Field");
		assertThat(numberWithoutGrouping.element().$(numberWithoutGrouping.valueTag()).getText()).isEqualTo("123456,00");
		assertThat(numberWithoutGrouping.getValue()).isEqualTo(new BigDecimal("123456.00"));
		DocShots.png(withoutGrouping.element(), ARTICLE, "img_usegrouping_list.png", WIDTH, HEIGHT);
		DocShots.png(withoutGrouping.element(), "new/v3.0.3", "CXBOX-1025-after.png", WIDTH, HEIGHT);
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("The useGrouping option in the Info widget")
	@Description("With useGrouping: false the number is shown without the spaces between the groups of digits, the default keeps them")
	void info() {
		var info = PlatformApp.screen("Number digits").secondLevelView("Info").info("Info title");
		var number = info.number("custom Field");
		assertThat(number.element().$(number.valueTag()).getText()).isNotEqualTo("123456,00");
		assertThat(number.getValue()).isEqualTo(new BigDecimal("123456.00"));

		var withoutGrouping = PlatformApp.screen("Number digits").secondLevelView("Info without grouping").info("Info title");
		var numberWithoutGrouping = withoutGrouping.number("custom Field");
		assertThat(numberWithoutGrouping.element().$(numberWithoutGrouping.valueTag()).getText()).isEqualTo("123456,00");
		assertThat(numberWithoutGrouping.getValue()).isEqualTo(new BigDecimal("123456.00"));
		DocShots.png(withoutGrouping.element(), ARTICLE, "img_usegrouping_info.png", WIDTH, HEIGHT);
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("The useGrouping option in the Form widget")
	@Description("With useGrouping: false the number is shown without the spaces between the groups of digits, the default keeps them")
	void form() {
		var form = PlatformApp.screen("Number digits").secondLevelView("Form").form("Form title");
		var number = form.number("custom Field");
		assertThat(number.element().$(number.valueTag()).getValue()).isNotEqualTo("123456,00");
		assertThat(number.getValue()).isEqualTo(new BigDecimal("123456.00"));

		var withoutGrouping = PlatformApp.screen("Number digits").secondLevelView("Form without grouping").form("Form title");
		var numberWithoutGrouping = withoutGrouping.number("custom Field");
		assertThat(numberWithoutGrouping.element().$(numberWithoutGrouping.valueTag()).getValue()).isEqualTo("123456,00");
		assertThat(numberWithoutGrouping.getValue()).isEqualTo(new BigDecimal("123456.00"));
		DocShots.png(withoutGrouping.element(), ARTICLE, "img_usegrouping_form.png", WIDTH, HEIGHT);
	}
}