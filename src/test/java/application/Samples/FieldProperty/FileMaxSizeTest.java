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
import java.io.File;
import java.net.URL;
import java.util.List;
import lombok.SneakyThrows;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * CXBOX-342. Max file size of the fileUpload field (<code>fields.setFileMaxSize</code>): the UI does not send
 * a larger file and shows the limit. The limit of the sample is 500 bytes: FILE_1.pdf (892 bytes) is over it,
 * FILE_1.txt (9 bytes) is under it.
 */
@DisplayName("FileUpload. Max file size of the field (setFileMaxSize)")
@Epic("application/Samples")
@Tag("application/Samples")
@Tag("FieldProperty")
@Feature(FileMaxSizeTest.ARTICLE)
public class FileMaxSizeTest extends BaseTestForSamples {

	static final String ARTICLE = "widget/fields/field/fileUpload";

	private static final String SCREEN = "FileUpload Max Size";

	@Test
	@Severity(CRITICAL)
	@Tag("Negative")
	@DisplayName("A file over the limit is not uploaded")
	@Description("A file bigger than fileMaxSize gets the status fileTooLarge and is not set in the field")
	//CXBOX-342
	void fileOverLimitIsNotUploaded() {
		var form = PlatformApp.screen(SCREEN).secondLevelView("Form").form("Form");
		var fileUpload = form.fileUpload("customField");
		var popup = fileUpload.setValue(getFileFromResource("FILE_1.pdf")).popup();
		popup.checkFileNameAndStatusUpload(ns -> assertThat(ns).isEqualTo(List.of(Pair.of("FILE_1.pdf", "fileTooLarge"))));
		DocShots.png(form.element(), ARTICLE, "img_maxsize_form.png", 1600, 1000);
		popup.close();
		fileUpload.checkNoFileInField();
	}

	@Test
	@Severity(CRITICAL)
	@Tag("Positive")
	@DisplayName("A file under the limit is uploaded")
	@Description("A file not bigger than fileMaxSize is uploaded as usual")
	//CXBOX-342
	void fileUnderLimitIsUploaded() {
		var form = PlatformApp.screen(SCREEN).secondLevelView("Form").form("Form");
		form.fileUpload("customField")
				.setValue(getFileFromResource("FILE_1.txt"))
				.popup()
				.checkFileNameAndStatusUpload(ns -> assertThat(ns).isEqualTo(List.of(Pair.of("FILE_1.txt", "done"))))
				.close();
	}

	@SneakyThrows
	private File getFileFromResource(String value) {
		URL resource = getClass().getClassLoader().getResource(value);
		if (resource == null) {
			throw new IllegalArgumentException("file is not found!");
		}
		return new File(resource.getFile());
	}

}
