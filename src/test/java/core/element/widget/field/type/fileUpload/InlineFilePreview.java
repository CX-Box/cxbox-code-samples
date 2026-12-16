package core.element.widget.field.type.fileUpload;

import static core.util.i18n.CoreMessageSource.message;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import core.element.widget.list.filter.header.modal.FileViewer;
import core.expectation.CxBoxExpectations;
import core.expectation.ExpectationPattern;
import io.qameta.allure.Allure;
import java.util.List;

/**
 * The inline preview of a fileUpload field with {@code "preview": {"mode": "inline"}} in Form, Info, AdditionalInfo:
 * the file is shown under the field, the eye of the field and the Fullscreen button of the image toolbar open it on the
 * whole screen.
 */
public class InlineFilePreview {

	private static final String PREVIEW = "div[class*='InlineFilePreview__wrapper']";

	private static final String FULLSCREEN = "div[class*='FullscreenLayout__root']";

	private static final String IMAGE_CONTROL = "[data-test-image-control]";

	private static final String READ_ONLY_VALUE = "button[class*='FileUpload__readOnlyFileButton']";

	private final SelenideElement widget;

	private final ExpectationPattern waitingForTests = new CxBoxExpectations();

	/**
	 * @param widget the widget of the field
	 */
	public InlineFilePreview(SelenideElement widget) {
		this.widget = widget;
	}

	/** The preview is shown under the field; waits for it up to the timeout of the tests. */
	public boolean isShown() {
		return Allure.step(message("inlinePreview.shown"), step -> {
			return widget.$(PREVIEW).is(Condition.visible, waitingForTests.getTimeout());
		});
	}

	/** The element of the preview. */
	public SelenideElement element() {
		return widget.$(PREVIEW).shouldBe(Condition.visible, waitingForTests.getTimeout());
	}

	/** The image of the preview is loaded and shown. */
	public SelenideElement image() {
		return Allure.step(message("inlinePreview.image"), step -> {
			return element().$("img").shouldBe(Condition.visible, waitingForTests.getTimeout());
		});
	}

	/** The pdf of the preview is shown. */
	public SelenideElement document() {
		return Allure.step(message("inlinePreview.document"), step -> {
			return element().$("object, embed, iframe, canvas").shouldBe(Condition.exist, waitingForTests.getTimeout());
		});
	}

	/** The share of the height of the preview taken by the pdf, from 0 to 1. */
	public double documentHeightShare() {
		return Allure.step(message("inlinePreview.documentHeight"), step -> {
			SelenideElement document = document();
			Number documentHeight = Selenide.executeJavaScript("return arguments[0].getBoundingClientRect().height;", document);
			Number previewHeight = Selenide.executeJavaScript("return arguments[0].getBoundingClientRect().height;", element());
			return documentHeight.doubleValue() / previewHeight.doubleValue();
		});
	}

	/** The share of the height of the field taken by the preview, from 0 to 1. */
	public double fieldHeightShare() {
		return Allure.step(message("inlinePreview.fieldHeight"), step -> {
			Number share = Selenide.executeJavaScript("var preview = arguments[0];"
					+ "var field = preview.closest(\"[class*='FileUpload__fieldRoot']\");"
					+ "return preview.getBoundingClientRect().height / field.getBoundingClientRect().height;", element());
			return share.doubleValue();
		});
	}

	/** The read-only value of the field above the preview: the file name with the download link. */
	public boolean isReadOnlyValueShown() {
		return Allure.step(message("inlinePreview.readOnlyValue"), step -> {
			return widget.$(READ_ONLY_VALUE).exists();
		});
	}

	/** The keys of the buttons of the image toolbar under the preview: rotate, zoom, reset, fullscreen, the "..." menu. */
	public List<String> imageControls() {
		return Allure.step(message("inlinePreview.imageControls"), step -> {
			return imageControls(element());
		});
	}

	/** Clicks the eye of the field: in the inline mode it opens the file on the whole screen. */
	public FileViewer openFullscreenByEye() {
		return Allure.step(message("inlinePreview.eye"), step -> {
			widget.$("span[class*='FileUpload__fileIconContainer'] > span")
					.shouldBe(Condition.visible, waitingForTests.getTimeout())
					.click();
			return fullscreen();
		});
	}

	/** The file shown on the whole screen. */
	public FileViewer fullscreen() {
		return new FileViewer(Selenide.$(FULLSCREEN).shouldBe(Condition.visible, waitingForTests.getTimeout()));
	}

	/** The keys of the buttons of the image toolbar on the whole screen. */
	public List<String> fullscreenImageControls() {
		return Allure.step(message("inlinePreview.imageControls"), step -> {
			SelenideElement fullscreen = Selenide.$(FULLSCREEN).shouldBe(Condition.visible, waitingForTests.getTimeout());
			fullscreen.$$(IMAGE_CONTROL).filter(Condition.visible).shouldBe(CollectionCondition.sizeGreaterThan(0), waitingForTests.getTimeout());
			return imageControls(fullscreen);
		});
	}

	private List<String> imageControls(SelenideElement root) {
		return root.$$(IMAGE_CONTROL).filter(Condition.visible).asFixedIterable().stream()
				.map(button -> button.getAttribute("data-test-image-control"))
				.toList();
	}

}
