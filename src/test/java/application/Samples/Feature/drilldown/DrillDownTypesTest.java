package application.Samples.Feature.drilldown;

import application.config.BaseTestForSamples;
import application.config.props.Env;
import core.config.selenide.BrowserDevTools;
import core.element.PlatformApp;
import core.element.widget.info.PlatformInfoWidget;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

//CXBOX-1050
/**
 * DrillDown Types article: an Info field for each type of the core. INNER and RELATIVE open the link in this tab, RELATIVE_NEW
 * and EXTERNAL_NEW in a new one; only external links are intercepted to keep the browser on the stand. "Copy link
 * address" of the tooltip gives the address of each type. The click of EXTERNAL takes the browser off the stand to
 * https://cxbox.org/: it is not clicked.
 */
@DisplayName("Drilldown. Types")
@Epic("Samples")
@Feature(DrillDownTypesTest.ARTICLE)
@Tag("Samples")
@Tag("Feature")
public class DrillDownTypesTest extends BaseTestForSamples {

	static final String ARTICLE = "features/element/drilldown/drilldowntype";

	private static final String SCREEN = "Feature Drilldown Types";

	/** The route of the form the links of the types INNER and RELATIVE open, the id of the record follows it */
	private static final String FORM_ROUTE = "#/screen/myexample3613/view/myexample3613form/myexample3613/";

	/** The links of RELATIVE and RELATIVE_NEW have the path of the application of the article: "ui/#/screen/…" */
	private static final String UI_PATH = "/ui/";

	/** The link of EXTERNAL and EXTERNAL_NEW */
	private static final String EXTERNAL = "https://cxbox.org/";

	/** "Copy link address" writes the clipboard: headless Chrome allows it only with the permission */
	@BeforeEach
	@Override
	public void beforeEach() {
		super.beforeEach();
		BrowserDevTools.grantClipboardPermission(Env.uri());
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("INNER opens the view of the application in this tab")
	@Description("The link \"/screen/…\" of the type INNER: the click opens the form of the record")
	void innerClick() {
		info().input("Custom Field Inner")
				.drilldown(url -> assertThat(url).contains(FORM_ROUTE.substring(1)));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("RELATIVE opens the path of the server in this tab")
	@Description("The link \"ui/#/screen/…\" of the type RELATIVE: the click opens the path from the root of the server")
	void relativeClick() {
		info().input("Custom Field Relative")
				.drilldown(url -> assertThat(url).startsWith(Env.uri().resolve(UI_PATH + FORM_ROUTE).toString()));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("RELATIVE_NEW opens the path of the server in a new tab")
	@Description("The link \"ui/#/screen/…\" of the type RELATIVE_NEW: the click opens the path from the root of the server in a new tab")
	void relativeNewClick() {
		info().input("Custom Field Relative New")
				.drilldownToNewTab(url -> assertThat(url).startsWith(Env.uri().resolve(UI_PATH + FORM_ROUTE).toString()));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("EXTERNAL_NEW passes the original URL to window.open")
	@Description("Clicking the field calls window.open once with the external URL from rowMeta and target _blank.")
	void externalNewClick() {
		info().input("Custom Field External New")
				.drilldownToExternalTab(url -> assertThat(url).isEqualTo(EXTERNAL));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("\"Copy link address\" copies the address of each type")
	@Description("The tooltip copies a full URL for each type. INNER uses /#/screen/…, RELATIVE and RELATIVE_NEW use /ui/#/screen/…, and both external types keep the original URL.")
	void copyLinks() {
		var info = info();
		info.input("Custom Field Inner")
				.copyDrilldownLink(url -> assertThat(url).as("INNER").startsWith(Env.uri().resolve("/" + FORM_ROUTE).toString()));
		info.input("Custom Field Relative")
				.copyDrilldownLink(url -> assertThat(url).as("RELATIVE").startsWith(Env.uri().resolve(UI_PATH + FORM_ROUTE).toString()));
		info.input("Custom Field Relative New")
				.copyDrilldownLink(url -> assertThat(url).as("RELATIVE_NEW").startsWith(Env.uri().resolve(UI_PATH + FORM_ROUTE).toString()));
		info.input("Custom Field External")
				.copyDrilldownLink(url -> assertThat(url).as("EXTERNAL").isEqualTo(EXTERNAL));
		info.input("Custom Field External New")
				.copyDrilldownLink(url -> assertThat(url).as("EXTERNAL_NEW").isEqualTo(EXTERNAL));
	}

	private static PlatformInfoWidget info() {
		return PlatformApp.screen(SCREEN)
				.secondLevelView("Drilldown Types")
				.info("Info");
	}
}
