package application.Samples.Feature.drilldown;

import application.config.BaseTestForSamples;
import application.config.props.Env;
import core.config.selenide.BrowserDevTools;
import core.element.PlatformApp;
import core.element.widget.list.realization.inline.list.PlatformListRowInline;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

//CXBOX-1050
/**
 * Sample 3632 covers link availability with drillDownKey and link types with drillDownTypeKey.
 * The tab "drillDownKey with drillDownTypeKey": the type "inner" of rowMeta and the type from the record field of
 * "drillDownTypeKey"; a field with "drillDownKey" and without "drillDown" is a link only where the record has a value, a field with
 * "drillDown": false is never a link.
 * The tab "Link and type from rowMeta" has the type relativeNew in rowMeta so it differs from the default inner.
 */
@DisplayName("Drilldown. Link availability and link types with drillDownKey and drillDownTypeKey")
@Epic("Samples")
@Feature(DrillDownKeyTest.ARTICLE)
@Tag("Samples")
@Tag("Feature")
public class DrillDownKeyTypeKeyTest extends BaseTestForSamples {

	private static final String SCREEN = "Feature Drilldown drillDownKey and drillDownTypeKey";

	/**
	 * The tab with the links of the records: the record with {@link #RECORD_ROUTE} has the type "relativeNew", with
	 * {@link #RECORD_ABSOLUTE} — "externalNew", with {@link #RECORD_ROUTE_WITHOUT_HASH} — no type; the column without "drillDown"
	 * has a link to the "Record" view only for records with a type
	 */
	private static final String TYPE_KEY_VIEW = "drillDownKey with drillDownTypeKey";

	/** The route of the view "Record" of a record */
	private static final String RECORD_TARGET = "#/screen/myexample3632/view/myexample3632form/myexample3632/";

	/** The link of a record: a route of the application as the address bar shows it */
	private static final String RECORD_ROUTE = "#/screen/myexample3632/view/myexample3632form";

	/** The link of a record: an absolute link */
	private static final String RECORD_ABSOLUTE = "https://cxbox.org/";

	/** The link of a record: a route of the application without "#" */
	private static final String RECORD_ROUTE_WITHOUT_HASH = "screen/myexample3632/view/myexample3632form";

	/** The column with "drillDownKey", "drillDownTypeKey" and the type "inner" of rowMeta */
	private static final String TYPE_KEY_FIELD = "Type from drillDownTypeKey (rowMeta: inner)";

	/** The column with "drillDownKey" and without "drillDown" */
	private static final String NO_DRILL_DOWN_FIELD = "drillDownKey without drillDown";

	@BeforeEach
	@Override
	public void beforeEach() {
		super.beforeEach();
		BrowserDevTools.grantClipboardPermission(Env.uri());
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Copy link address keeps the plain text data URL from the record")
	@Description("The record supplies the type external and a plain text URL. The tooltip copies the original address.")
	void copyRecordDataUrl() {
		String link = "data:text/plain,CXBOX-1050";
		typeKeyRow(link).input(TYPE_KEY_FIELD)
				.copyDrilldownLink(url -> assertThat(url).isEqualTo(link));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("externalNew from the record takes precedence over inner from rowMeta")
	@Description("Clicking the field calls window.open once with the original external URL and target _blank.")
	void typeKeyExternalNewClick() {
		typeKeyRow(RECORD_ABSOLUTE).input(TYPE_KEY_FIELD)
				.drilldownToExternalTab(url -> assertThat(url).isEqualTo(RECORD_ABSOLUTE));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("relativeNew from the record takes precedence over inner from rowMeta")
	@Description("Clicking the field opens the record URL in a new tab even though rowMeta specifies inner.")
	void typeKeyOverMetaType() {
		typeKeyRow(RECORD_ROUTE).input(TYPE_KEY_FIELD)
				.drilldownToNewTab(url -> assertThat(url).isEqualTo(Env.uri().resolve("/" + RECORD_ROUTE).toString()));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("An empty record type uses relativeNew from rowMeta")
	@Description("The record supplies the list URL. Only rowMeta supplies the type that opens it in a new tab.")
	void typeKeyEmptyMetaType() {
		var row = fallbackRows()
				.filter(r -> "List from the record".equals(r.input("With drillDown").getValue()))
				.findFirst().orElseThrow();
		String list = "/#/screen/myexample3632/view/myexample3632list/myexample3632/" + row.recordId();
		row.input("With drillDown").drilldownToNewTab(url -> assertThat(url).isEqualTo(Env.uri().resolve(list).toString()));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("With drillDown set to true and no record URL, rowMeta supplies both the URL and the type")
	@Description("The form opens in a new tab using relativeNew from rowMeta. The record type externalNew is ignored because the record URL is empty.")
	void emptyRecordLinkUsesMetaLinkAndType() {
		var row = rowWithTypeAndNoLink();
		String form = Env.uri().resolve("/" + RECORD_TARGET + row.recordId()).toString();
		row.input("With drillDown").drilldownToNewTab(url -> assertThat(url).isEqualTo(form));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("When drillDown is omitted and the record URL is empty, the rowMeta link is ignored")
	@Description("Both fields have the same rowMeta link and an empty URL in the record. Only the field with drillDown set to true is a link.")
	void emptyRecordLinkWithoutDrillDownIgnoresMetaLink() {
		var row = rowWithTypeAndNoLink();
		row.input("With drillDown").checkDrillDownSupported(isLink -> assertThat(isLink).isTrue());
		row.input("Without drillDown").checkDrillDownSupported(isLink -> assertThat(isLink).isFalse());
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Copy link address uses relativeNew from the record")
	@Description("The record URL already contains the hash. The inner type of rowMeta would add a second one.")
	void copyRelativeNewFromRecord() {
		typeKeyRow(RECORD_ROUTE).input(TYPE_KEY_FIELD)
				.copyDrilldownLink(url -> assertThat(url).isEqualTo(Env.uri().resolve("/" + RECORD_ROUTE).toString()));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("When drillDown is omitted, the field is a link if drillDownKey points to a nonempty URL")
	@Description("Clicking the field opens the form for the selected record in the current tab.")
	void keyWithoutDrillDownLink() {
		var row = typeKeyRow(RECORD_ABSOLUTE);
		row.input(NO_DRILL_DOWN_FIELD)
				.drilldown(url -> assertThat(url).isEqualTo(Env.uri().resolve(RECORD_TARGET + row.recordId()).toString()));
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("When drillDown is omitted, an empty URL in the record leaves the field as plain text")
	@Description("The cell contains text, but the field referenced by drillDownKey is empty. The cell has no link.")
	void keyWithoutDrillDownEmptyValue() {
		typeKeyRow(RECORD_ROUTE_WITHOUT_HASH).input(NO_DRILL_DOWN_FIELD)
				.checkDrillDownSupported(isLink -> assertThat(isLink).isFalse());
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("Setting drillDown to false disables both the record link and the rowMeta link")
	@Description("Both fields reference the same record URL. Only the field with drillDown omitted is a link, even though rowMeta also supplies a URL for the disabled field.")
	void disabledDrillDownWithRecordLink() {
		var row = typeKeyRow(RECORD_ABSOLUTE);
		row.input(NO_DRILL_DOWN_FIELD).checkDrillDownSupported(isLink -> assertThat(isLink).isTrue());
		row.input("drillDownKey with drillDown disabled").checkDrillDownSupported(isLink -> assertThat(isLink).isFalse());
	}

	/** The row of the tab "drillDownKey with drillDownTypeKey" with the link: the column "Link" shows it */
	private static PlatformListRowInline typeKeyRow(String link) {
		return PlatformApp.screen(SCREEN)
				.secondLevelView(TYPE_KEY_VIEW)
				.listInline("List: drillDownKey with drillDownTypeKey")
				.rows().streamCurrentPage()
				.filter(row -> link.equals(row.input("Link").getValue()))
				.findFirst().orElseThrow();
	}

	private static Stream<PlatformListRowInline> fallbackRows() {
		return PlatformApp.screen(SCREEN)
				.secondLevelView("Link and type from rowMeta")
				.listInline("List: relativeNew from rowMeta")
				.rows().streamCurrentPage();
	}

	private static PlatformListRowInline rowWithTypeAndNoLink() {
		// The row with a record link has an empty Link type cell, so read the type only on rows without a link.
		return fallbackRows()
				.filter(row -> "Record form from rowMeta".equals(row.input("With drillDown").getValue()))
				.filter(row -> "externalNew".equals(row.input("Link type").getValue()))
				.findFirst().orElseThrow();
	}
}
