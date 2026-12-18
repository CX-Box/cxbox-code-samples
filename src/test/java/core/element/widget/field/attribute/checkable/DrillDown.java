package core.element.widget.field.attribute.checkable;

import static core.element.PlatformApp.config;
import static core.util.i18n.CoreMessageSource.message;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import core.element.widget.AbstractWidget;
import core.element.widget.field.AbstractField;
import core.element.widget.field.PlatformFieldType;
import core.expectation.ExpectationPattern;
import core.page.Sidebar;
import io.qameta.allure.Allure;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.url;


public interface DrillDown<W extends AbstractWidget<ExpectationPattern, W>, VF, V, SELF extends DrillDown<W, VF, V, SELF>> extends AbstractField<ExpectationPattern, W, VF, SELF> {

	/**
	 * The drilldown link of the field: the click follows it, the hover shows its tooltip
	 */
	default SelenideElement drilldownLink() {
		String drilldownHolder = config().selectors.drilldown;
		if (
				this.fieldType().equals(PlatformFieldType.DATE_TIME_WITH_SECONDS_LIST)
						|| this.fieldType().equals(PlatformFieldType.DATE)
						|| this.fieldType().equals(PlatformFieldType.DATE_TIME)
						|| this.fieldType().equals(PlatformFieldType.MONEY)
						|| this.fieldType().equals(PlatformFieldType.TEXT)) {
			drilldownHolder = config().selectors.drilldownText;
		}
		return element().find(drilldownHolder);
	}

	@SuppressWarnings("unchecked")
	// TODO >> !! >> drilldown with filter ( on self !!!)
	default void drilldown(Consumer<V> consumer) {
		Allure.step(message("field.drilldown", getFieldIdentifier()), step -> {
			String oldUrl = WebDriverRunner.url();
			drilldownLink().click();
			webdriver().shouldNotHave(url(oldUrl), Duration.ofMillis(widget().getExpectations().getTimeout().toMillis()));
			$x("//body").exists();
			String newUrl = WebDriverRunner.url();
			consumer.accept((V) newUrl);

			return (SELF) this;
		});

	}

	/** Clicks an internal link and reads the URL in the tab opened by the application. */
	@SuppressWarnings("unchecked")
	default SELF drilldownToNewTab(Consumer<String> consumer) {
		return Allure.step(message("field.drilldownToNewTab", getFieldIdentifier()), step -> {
			inNewTab(() -> drilldownLink().click(), consumer);
			return (SELF) this;
		});
	}

	/** External sites must not be loaded by the test. Check the URL and target passed to window.open. */
	@SuppressWarnings("unchecked")
	default SELF drilldownToExternalTab(Consumer<String> consumer) {
		return Allure.step(message("field.drilldownToNewTab", getFieldIdentifier()), step -> {
			Selenide.executeJavaScript("""
					const calls = [];
					window.__drilldownNewTab = { calls, open: window.open };
					window.open = (url, target = '_blank') => { calls.push([url, target]); return null; };
					""");
			try {
				drilldownLink().click();
				List<List<String>> calls = Selenide.Wait().withTimeout(widget().getExpectations().getTimeout())
						.until(driver -> Selenide.executeJavaScript("""
								const calls = window.__drilldownNewTab.calls;
								return calls.length ? calls : null;
								"""));
				if (calls.size() != 1 || !"_blank".equals(calls.get(0).get(1))) {
					throw new AssertionError("Expected one new tab for " + getFieldIdentifier() + ", got " + calls);
				}
				consumer.accept(calls.get(0).get(0));
			} finally {
				Selenide.executeJavaScript("""
						window.open = window.__drilldownNewTab.open;
						delete window.__drilldownNewTab;
						""");
			}
			return (SELF) this;
		});
	}

	/** Opens the internal link from the tooltip in a new tab. */
	@SuppressWarnings("unchecked")
	default SELF drilldownInNewTab(Consumer<String> consumer) {
		return Allure.step(message("field.drilldownInNewTab", getFieldIdentifier()), step -> {
			inNewTab(() -> pressDrilldownTooltip(config().selectors.drilldownInNewTab), consumer);
			return (SELF) this;
		});
	}

	/**
	 * The tooltip button "Copy link address" ("drillDownTooltip": newAndCopy): gives the address the application copies.
	 * The clipboard is read the way a user does, see {@link Sidebar#readClipboard()}; the test class grants the clipboard
	 * permission first ({@link core.config.selenide.BrowserDevTools#grantClipboardPermission}). The application confirms the copy
	 * with a notification: the clipboard is read after a new one, so the link of a previous copy is not taken for this one.
	 * The notifications already shown are marked first: they close on their own, so their number tells nothing
	 */
	@SuppressWarnings("unchecked")
	default SELF copyDrilldownLink(Consumer<String> consumer) {
		return Allure.step(message("field.copyDrilldownLink", getFieldIdentifier()), step -> {
			String notification = config().selectors.successNotification;
			Selenide.executeJavaScript("document.querySelectorAll(arguments[0]).forEach(n => n.dataset.testShown = 'true');", notification);
			pressDrilldownTooltip(config().selectors.drilldownCopyLink);
			$$(notification + ":not([data-test-shown]) " + config().selectors.notificationMessage)
					.findBy(Condition.exactText("Link copied successfully"))
					.shouldBe(Condition.visible, widget().getExpectations().getTimeout());
			consumer.accept(new Sidebar().readClipboard());
			return (SELF) this;
		});
	}

	/**
	 * Hovers the link and presses the button of its tooltip
	 */
	private void pressDrilldownTooltip(String button) {
		drilldownLink().hover();
		$$(config().selectors.drilldownTooltip + " " + button).findBy(Condition.visible)
				.shouldBe(Condition.visible, widget().getExpectations().getTimeout())
				.click();
	}

	/** Only close tabs created by this action, including when a URL assertion fails. */
	private void inNewTab(Runnable action, Consumer<String> consumer) {
		var driver = WebDriverRunner.getWebDriver();
		String original = driver.getWindowHandle();
		String originalUrl = driver.getCurrentUrl();
		var tabs = driver.getWindowHandles();
		var wait = Selenide.Wait().withTimeout(widget().getExpectations().getTimeout());
		try {
			action.run();
			wait.until(ExpectedConditions.numberOfWindowsToBe(tabs.size() + 1));
			String opened = driver.getWindowHandles().stream().filter(handle -> !tabs.contains(handle)).findFirst().orElseThrow();
			Selenide.switchTo().window(opened);
			wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe("about:blank")));
			consumer.accept(driver.getCurrentUrl());
		} finally {
			for (String handle : driver.getWindowHandles()) {
				if (!tabs.contains(handle)) {
					Selenide.switchTo().window(handle);
					Selenide.closeWindow();
				}
			}
			Selenide.switchTo().window(original);
		}
		webdriver().shouldHave(url(originalUrl), widget().getExpectations().getTimeout());
	}
}
