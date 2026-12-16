package application.Samples.Feature.inlinePreview;

import application.config.BaseTestForSamples;
import core.element.PlatformApp;
import core.element.widget.field.type.fileUpload.InlineFilePreview;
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

//CXBOX-1305
/** The fileUpload field with preview.mode inline in Form and the Form-like widgets: the file is shown under the field. */
@DisplayName("FileUpload. Inline preview in Form and Form-like widgets")
@Epic("Samples")
@Feature(FileUploadInlinePreviewTest.ARTICLE)
@Tag("Samples")
@Tag("FileUpload")
public class FileUploadInlinePreviewTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/fields/field/fileUpload";

	private static final String SCREEN = "FileUpload inline preview";

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Form: the file is shown under the field")
	@Description("The fileUpload field with preview.mode inline shows the image under the field, with the image toolbar")
	void form() {
		var form = PlatformApp.screen(SCREEN).secondLevelView("Form").form("Form title");
		assertThat(form.fileUpload("Custom Field").element().$("[class*='downloadLink'][title]").getAttribute("title"))
				.endsWith("Floor plan.png");
		var preview = new InlineFilePreview(form.element());
		boolean shown = preview.isShown();
		if (shown) {
			preview.image();
		}
		// the picture of the release notes is taken before the check: without the change it shows the field alone
		DocShots.png(form.element(), "new/v3.0.3", "CXBOX-1305-form-after.png", 1600, 1000, 16);
		assertThat(shown).isTrue();
		assertThat(preview.imageControls()).contains("rotateCounterClockwise", "rotateClockwise");
		DocShots.png(form.element(), ARTICLE, "inline_form.png", 1600, 1000, 16);
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("Info: the file is shown under the field")
	@Description("The read-only fileUpload field with preview.mode inline shows the pdf under the field, on the whole height")
	void info() {
		var info = PlatformApp.screen(SCREEN).secondLevelView("Info").info("Info title");
		info.fileUpload("Custom Field").checkFileNameInField(name -> assertThat(name).isEqualTo("Contract.pdf"));
		var preview = new InlineFilePreview(info.element());
		assertThat(preview.isShown()).isTrue();
		preview.document();
		// the pdf takes the whole preview, not the default height of <object>
		assertThat(preview.documentHeightShare()).isGreaterThan(0.9);
		DocShots.png(info.element(), ARTICLE, "inline_info.png", 1600, 1000, 16);
	}

	@Test
	@Tag("Positive")
	@DisplayName("Info without file: the preview takes the whole field")
	@Description("The read-only fileUpload field with preview.mode inline and no file: no empty file name line above the preview")
	void infoWithoutFile() {
		var info = PlatformApp.screen(SCREEN).secondLevelView("Info without file").info("Info title");
		var preview = new InlineFilePreview(info.element());
		assertThat(preview.isShown()).isTrue();
		assertThat(preview.isReadOnlyValueShown()).isFalse();
		assertThat(preview.fieldHeightShare()).isGreaterThanOrEqualTo(0.99);
	}

	@Test
	@Tag("Positive")
	@DisplayName("AdditionalInfo: the file is shown under the field")
	@Description("The fileUpload field with preview.mode inline shows the pdf under the field in AdditionalInfo")
	void additionalInfo() {
		var view = PlatformApp.screen(SCREEN).secondLevelView("AdditionalInfo");
		var additionalInfo = view.additionalInfo("AdditionalInfo title");
		var preview = new InlineFilePreview(additionalInfo.element());
		assertThat(preview.isShown()).isTrue();
		preview.document();
		assertThat(preview.documentHeightShare()).isGreaterThan(0.9);
		DocShots.png(ARTICLE, "inline_additionalinfo.png", 1600, 1000);
	}

	@Test
	@Tag("Positive")
	@DisplayName("Eye of the field opens the file on the whole screen")
	@Description("In the inline mode the eye of the field opens the fullscreen, the cross returns to the form")
	void fullscreenByEye() {
		var form = PlatformApp.screen(SCREEN).secondLevelView("Form").form("Form title");
		var preview = new InlineFilePreview(form.element());
		preview.image();
		DocShots.gif(ARTICLE, "inline_fullscreen.gif", 1600, 1000, DocShots.Frame.WITH_SIDEBAR);
		var viewer = preview.openFullscreenByEye();
		assertThat(viewer.getTitle()).isEqualTo("Floor plan.png");
		assertThat(preview.fullscreenImageControls()).contains("rotateCounterClockwise", "rotateClockwise");
		viewer.closeFullscreen();
		DocShots.stop();
		assertThat(preview.isShown()).isTrue();
	}

	@Test
	@Tag("Positive")
	@DisplayName("hideImageControl hides the image toolbar of the inline preview")
	@Description("preview.hideImageControl = true: the inline preview has no toolbar, the fullscreen still has it")
	void hideImageControl() {
		var form = PlatformApp.screen(SCREEN).secondLevelView("Without image toolbar").form("Form title");
		var preview = new InlineFilePreview(form.element());
		preview.image();
		assertThat(preview.imageControls()).isEmpty();
		DocShots.png(form.element(), ARTICLE, "inline_notoolbar.png", 1600, 1000, 16);
		preview.openFullscreenByEye();
		assertThat(preview.fullscreenImageControls()).contains("rotateCounterClockwise", "rotateClockwise");
		preview.fullscreen().closeFullscreen();
	}

}
