package application.Samples.Feature.signInAgain;

import application.config.BaseTestForSamples;
import com.codeborne.selenide.Selenide;
import core.config.selenide.BrowserDevTools;
import org.junit.jupiter.api.AfterEach;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Selenide.switchTo;

/**
 * The cleanup the tests of the authorization share. The browser is shared by the tests of a fork, so nothing of such a test may
 * outlive it, even a failed one: neither a frozen tab, a tab it opened, a blocked or delayed network, nor the storage of the
 * application with the overrides of the build constants and a token whose end was moved.
 * <p>
 * Every step is done on its own: one that cannot be done (a window that is gone, a devtools session in a bad state) used to take
 * the logout down with it, and the next test of the fork then started with the state of this one. The logout is last and always
 * runs: it leaves the browser in the one state {@link BaseTestForSamples#beforeEach()} expects - signed out, storage and cookies
 * empty.
 */
public abstract class SignInAgainBaseTest extends BaseTestForSamples {

	@AfterEach
	public void cleanUpBrowser() {
		quietly("unblock the network", () -> BrowserDevTools.blockUrls(List.of()));
		quietly("take the delay off the network", () -> BrowserDevTools.delayNetwork(Duration.ZERO));
		quietly("close the tabs the test opened", SignInAgainBaseTest::closeExtraTabs);
		quietly("unfreeze the tab", BrowserDevTools::unfreezeTab);
		// not quietly: a logout that does not work out is a problem of its own and has to be seen
		logout();
	}

	/**
	 * A test that opened tabs of its own must not leave them behind. A frozen tab does not close, so it is unfrozen first.
	 */
	private static void closeExtraTabs() {
		while (switchTo().window(0).getWindowHandles().size() > 1) {
			switchTo().window(1);
			quietly("unfreeze the tab being closed", BrowserDevTools::unfreezeTab);
			Selenide.closeWindow();
		}
		switchTo().window(0);
	}

}
