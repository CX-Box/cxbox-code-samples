package application.Samples.Export;

import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;

import application.config.BaseTestForSamples;
import core.element.PlatformApp;
import core.element.screen.view.PlatformView;
import core.util.DocShots;
import core.util.Excel;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * CXBOX-1478: Excel export of the tree widgets - Tree, AssocTreePopup, PickTreePopup.
 * The export was hidden for them by a hardcoded flag in TreeTable; now `options.export` works as on a List.
 */
@DisplayName("Export to Excel. Tree, AssocTreePopup and PickTreePopup")
@Epic("Samples")
@Feature(ExportExcelTreeTest.ARTICLE)
@Tag("Samples")
@Tag("Export")
public class ExportExcelTreeTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/type/property/export/excel";

	private static final String SCREEN = "Excel export of tree widgets";

	/** The folder of the release notes the picture of the ticket goes to. */
	private static final String RELEASE = "new/v3.0.3";

	private static final int WIDTH = 1600;

	private static final int HEIGHT = 900;

	/** Window of the GIFs of the article: the widget without the side menu. */
	private static final int PAGE_WIDTH = 1660;

	private static final int PAGE_HEIGHT = 760;

	/** Window of the GIFs with a tree popup: the popup is centered in the window. */
	private static final int POPUP_WIDTH = 1400;

	private static final int POPUP_HEIGHT = 860;

	/** The sample loads 1 root record and 4 children in every business component. */
	private static final int RECORDS = 5;

	//CXBOX-1478
	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Tree: the gear exports the whole business component, not the loaded node only")
	@Description("options.export of a Tree widget shows Excel in the gear; the file holds the columns of the widget, the technical id and all the records of the business component")
	void exportTree() {
		var tree = PlatformApp.screen(SCREEN).secondLevelView("Tree").treeByName("myexample1478tree");
		tree.waitLoaded();

		DocShots.gif(ARTICLE, "export_excel_tree.gif", PAGE_WIDTH, PAGE_HEIGHT, DocShots.Frame.WITHOUT_SIDEBAR);
		tree.rows().row(0).expandRow();
		tree.waitLoaded();
		File file = tree.settings().download("Excel");
		DocShots.stop();

		assertThat(file.getName()).startsWith("Tree 1478 ").endsWith(".xlsx");
		// the service fields of the tree are hidden, the export adds the technical column id after the columns of the widget
		assertThat(Excel.headers(file)).containsExactly("Custom Field", "Custom Field Number", "id");
		assertThat(Excel.values(file, "Custom Field")).hasSize(RECORDS).contains("tree data 1", "tree data 5");
	}

	//CXBOX-1478
	@Test
	@Tag("Positive")
	@DisplayName("AssocTreePopup: the gear of the popup exports its business component")
	@Description("options.export of an AssocTreePopup shows Excel in the gear above the tree of the popup; the file holds the records of the business component of the popup")
	void exportAssocTreePopup() {
		var form = form();

		DocShots.gif(ARTICLE, "export_excel_assoctree.gif", POPUP_WIDTH, POPUP_HEIGHT, DocShots.Frame.WITH_SIDEBAR);
		var popup = form.multivalueTree("Custom Field Multivalue").openPopup();
		var tree = popup.tree();
		tree.waitLoaded();
		tree.rows().row(0).expandRow();
		tree.waitLoaded();
		File file = tree.settings().download("Excel");
		DocShots.stop();

		// the gear of the popup: the picture of the release notes
		tree.settings().open();
		DocShots.png(RELEASE, "CXBOX-1478-after.png", WIDTH, HEIGHT);
		tree.settings().close();

		assertThat(file.getName()).startsWith("AssocTreePopup 1478 ").endsWith(".xlsx");
		assertThat(Excel.headers(file)).containsExactly("Custom Field", "Custom Field Number", "id");
		assertThat(Excel.values(file, "Custom Field")).hasSize(RECORDS).contains("assoc data 1", "assoc data 5");
		popup.closeModal();
	}

	//CXBOX-1478
	@Test
	@Tag("Positive")
	@DisplayName("PickTreePopup: the gear of the popup exports its business component")
	@Description("options.export of a PickTreePopup shows Excel in the gear above the tree of the popup; the file holds the records of the business component of the popup")
	void exportPickTreePopup() {
		var form = form();

		DocShots.gif(ARTICLE, "export_excel_picktree.gif", POPUP_WIDTH, POPUP_HEIGHT, DocShots.Frame.WITH_SIDEBAR);
		var popup = form.pickTree("Custom Field PickTree").openPopup();
		var tree = popup.tree();
		tree.waitLoaded();
		tree.rows().row(0).expandRow();
		tree.waitLoaded();
		File file = tree.settings().download("Excel");
		DocShots.stop();

		assertThat(file.getName()).startsWith("PickTreePopup 1478 ").endsWith(".xlsx");
		assertThat(Excel.headers(file)).containsExactly("Custom Field", "Custom Field Number", "id");
		assertThat(Excel.values(file, "Custom Field")).hasSize(RECORDS).contains("pick data 1", "pick data 5");
		popup.close();
	}

	//CXBOX-1478
	@Test
	@Tag("Positive")
	@DisplayName("The filter of a column is applied to the export of a tree popup")
	@Description("The rows of the file are the found records of the filter, not all the records of the business component")
	void exportAssocTreePopupWithFilter() {
		var popup = form().multivalueTree("Custom Field Multivalue").openPopup();
		var tree = popup.tree();
		tree.waitLoaded();
		tree.headers().filter(fb -> fb.input("Custom Field", "data 3"));
		tree.waitLoaded();

		File file = tree.settings().download("Excel");

		List<String> values = Excel.values(file, "Custom Field");
		assertThat(values).isNotEmpty().allMatch(value -> value.contains("data 3"));
		tree.headers().clearFilters();
		popup.closeModal();
	}

	private static PlatformView view() {
		return PlatformApp.screen(SCREEN).secondLevelView("AssocTreePopup and PickTreePopup");
	}

	private static core.element.widget.form.PlatformFormWidget form() {
		return view().formByName("myexample1478form");
	}

}
