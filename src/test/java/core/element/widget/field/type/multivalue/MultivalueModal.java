package core.element.widget.field.type.multivalue;

import static core.element.PlatformApp.config;
import static core.util.i18n.CoreMessageSource.message;

import com.codeborne.selenide.*;
import com.google.common.base.Preconditions;
import core.element.widget.AbstractWidget;
import core.element.widget.list.realization.inline.list.PlatformListPopupWidgetInline;
import core.element.widget.type.PlatformTypeWidgets;
import core.expectation.ExpectationPattern;
import core.util.report.StepReport;
import io.qameta.allure.Allure;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byTagAndText;
import static com.codeborne.selenide.Selenide.$;

@Slf4j
public class MultivalueModal<W extends AbstractWidget<ExpectationPattern, W>> {

	/** The next arrow of the pagination without page numbers (ArrowPagination) */
	private static final String ARROW_NEXT = "[data-test-widget-list-pagination-next=\"true\"]";

	protected final W widget;

	protected final SelenideElement modal;

	private String name;

	public MultivalueModal(W widget) {
		this(widget, "AssocListPopup");
	}

	protected MultivalueModal(W widget, String popupType) {
		this.widget = widget;
		this.modal = $("div" + config().selectors.widgetTypeAttribute(popupType))
				.shouldBe(visible, widget.getExpectations().getOverTimeout())
				.shouldBe(exist, widget.getExpectations().getOverTimeout());
		name();
	}

	public SelenideElement element() {
		return modal;
	}

	/** The list of the popup with the standard List API: rows, headers, full text search. */
	public PlatformListPopupWidgetInline list() {
		return new PlatformListPopupWidgetInline(PlatformTypeWidgets.ASSOC_LIST_POPUP, name());
	}

	/** The widget name is read once: the popup may be closed by the time the widget of the popup is asked for. */
	protected String name() {
		if (name == null) {
			name = modal.getAttribute("data-test-widget-name");
		}
		return name;
	}

	public void setValues(String name, List<String> values) {
		var missing = new ArrayList<>(values);
		while (true) {
			missing.removeAll(setValuesOnCurrentPage(name, values, true));
			// the values are often on the first pages: the popup is not turned to its end once every value is ticked
			if (missing.isEmpty() || isLastPage()) {
				break;
			}
			pressRight(1);
		}
		close();
	}

	protected boolean isLastPage() {
		var arrow = this.modal.$(ARROW_NEXT);
		if (arrow.exists()) {
			return !arrow.isEnabled();
		}
		return this.modal
				.$("li.ant-pagination-next[aria-disabled=\"true\"]")
				.is(Condition.anyOf(Condition.visible, Condition.enabled));
	}

	protected void pressRight(int number) {
		Allure.step(message("modal.nextPage"), step -> {
			step.parameter(message("parameter.clicks"), number);

			for (int i = 0; i < number; i++) {
				var arrow = this.modal.$(ARROW_NEXT);
				if (arrow.exists()) {
					// no page number to wait for: the next page is open when its first row is another one
					var firstRow = rows().first().getAttribute("data-row-key");
					arrow.shouldBe(Condition.enabled, widget.getExpectations().getTimeout()).click();
					rows().first().shouldNotHave(Condition.attribute("data-row-key", firstRow), widget.getExpectations().getTimeout());
				} else if (getPages() > 1) {
					var page = Integer.parseInt(this.modal.$("li.ant-pagination-item-active").getAttribute("title"));
					this.modal.$("i[class=\"anticon anticon-right\"]")
							.shouldBe(Condition.visible, widget.getExpectations().getOverTimeout())
							.click();
					// the next page is open when its number is active, as the table waits for its page
					this.modal.$("li.ant-pagination-item-active[title=\"" + (page + 1) + "\"]")
							.should(Condition.exist, widget.getExpectations().getTimeout());
				}

			}
		});
	}

	private int getPages() {
		return Allure.step(message("modal.pages"), step -> {

			return modal.$("div[data-test-widget-list-pagination=\"true\"]")
					.shouldBe(Condition.visible, widget.getExpectations().getOverTimeout())
					.$$("li[tabindex=\"0\"]").size();
		});
	}

	protected ElementsCollection rows() {
		return modal.$$(By.cssSelector("table > tbody > tr"));
	}

	/**
	 * Ticks or unticks the values found on the open page and gives them
	 */
	protected List<String> setValuesOnCurrentPage(String columnName, List<String> values, Boolean status) {
		widget.getExpectations().getWaitAllElements(this.modal);
		modal.shouldBe(Condition.visible, widget.getExpectations().getTimeout());
		var found = rows()
				.shouldBe(CollectionCondition.sizeGreaterThan(0))
				.stream()
				.map(r -> Map.entry(r, StepReport.read(message("modal.row"), () -> getColumnByName(columnName, r).getText())))
				.filter(row -> values.contains(row.getValue()))
				.toList();
		found.forEach(row -> StepReport.service(message(status ? "modal.check" : "modal.uncheck", row.getValue()), () -> {
					SelenideElement checkbox = getSelectionRow(row.getKey());
					if (checkbox.isSelected() != status) {
						checkbox.click();
					}
					// the popup re-renders after a click: the state is checked, not assumed
					checkbox.shouldBe(status ? Condition.selected : Condition.not(Condition.selected), widget.getExpectations().getTimeout());
				}));
		return found.stream().map(Map.Entry::getValue).toList();
	}

	protected SelenideElement getSelectionRow(SelenideElement row) {
		return row.$(By.cssSelector("td[class='ant-table-selection-column']"))
				.$(By.tagName("input"))
				.shouldBe(Condition.enabled);
	}

	protected SelenideElement getColumnByName(String columnName, SelenideElement row) {
		for (var i = 1; i <= widget.getExpectations().getRetryNumber(); i++) {
			try {
				SelenideElement column = row.$$(By.tagName("td"))
						.shouldBe(CollectionCondition.sizeGreaterThan(0))
						.get(getColumnNumber(columnName, getColumnNames()))
						.shouldBe(Condition.visible, widget.getExpectations().getTimeout());
				if (column.exists()) {
					return column;
				}
			} catch (StaleElementReferenceException ex) {
				log.error("The element is outdated. Attempt number: {}", i, ex);
			}
		}
		throw new RuntimeException("Time is over...");
	}

	private int getColumnNumber(String columnName, List<String> columnNames) {
		widget.getExpectations().getWaitAllElements(modal);
		Preconditions.checkNotNull(columnNames, "columnNames must not be null");
		int number = columnNames.indexOf(columnName);
		Preconditions.checkArgument(number >= 0, "No column with name '%s' found", columnName);
		return number;
	}

	protected List<String> getColumnNames() {
		for (int i = 1; i < widget.getExpectations().getRetryNumber(); i++) {
			try {
				return this.modal
						.$(By.tagName("table"))
						.$(By.tagName("thead"))
						.shouldBe(Condition.visible, widget.getExpectations().getTimeout())
						.$$(By.tagName("th"))
						.stream()
						.map(th -> th.getAttribute(headerTitleAttribute()))
						.collect(Collectors.toList());
			} catch (StaleElementReferenceException ex) {
				log.error("Stale element reference exception occurred while getting column names. Retrying...{}", i, ex);
			}
		}
		throw new RuntimeException("Time is over...");
	}

	protected String headerTitleAttribute() {
		return "data-test-widget-list-header-column-title";
	}

	protected SelenideElement getSubmitButton() {
		return this.modal
				.$(config().selectors.multivalueSave)
				.shouldBe(Condition.visible, widget.getExpectations().getTimeout());
	}

	public void close() {
		Allure.step(message("modal.close"), step -> {

			getSubmitButton()
					.click();
		});
	}

	public void clear(Boolean close) {
		Allure.step(message("modal.clear"), step -> {
			ElementsCollection icons = this.modal
					.$("div[class=\"ant-modal-title\"]")
					.shouldBe(Condition.visible, widget.getExpectations().getTimeout())
					.$$("i[aria-label=\"icon: close\"]");
			List<SelenideElement> listIcons = new ArrayList<>(icons.stream().toList());
			Collections.reverse(listIcons);
			for (SelenideElement i : listIcons) {
				i.shouldBe(Condition.visible, widget.getExpectations().getTimeout());
				widget.getExpectations().getWaitAllElements(i);
				i.click();
			}
			if (close) {
				close();
			}
		});
	}

	public void clearWithValue(String value, Boolean close) {
		Allure.step(message("modal.clear"), step -> {
			this.modal
					.$("div[class=\"ant-modal-title\"]")
					.shouldBe(Condition.visible, widget.getExpectations().getTimeout())
					.$(byTagAndText("span", value))
					.$("i[aria-label=\"icon: close\"]")
					.click();

			if (close) {
				close();
			}
		});

	}

	public void setValueAll() {
		setValueAll(false);

//		close();
	}

	public void setValueAll(boolean close) {
		Allure.step(message("modal.selectAll"), step -> {
			while (true) {
				if (!getCheckBoxAll().isSelected()) {
					getCheckBoxAll().click();
				}

				if (isLastPage()) {
					break;
				}

				pressRight(1);

			}
		});
		if (close) {
			close();
		}
	}

	protected SelenideElement getCheckBoxAll() {
		return this.modal
				.$("thead[class=\"ant-table-thead\"]")
				.shouldBe(Condition.visible, widget.getExpectations().getTimeout())
				.$("th[class=\"ant-table-selection-column\"]")
				.$(By.tagName("input"));
	}
}
