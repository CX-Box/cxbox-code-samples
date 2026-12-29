package core.element.widget.field.type.multipleSelect;

import core.util.report.StepReport;
import static core.util.i18n.CoreMessageSource.message;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import core.element.widget.AbstractWidget;
import core.element.widget.PlatformIdentifier;
import core.element.widget.field.AbstractFieldImpl;
import core.element.widget.field.FieldType;
import core.element.widget.field.PlatformFieldType;
import core.element.widget.field.attribute.checkable.*;
import core.element.widget.field.attribute.custom.Clear;
import core.expectation.ExpectationPattern;
import io.qameta.allure.Allure;
import lombok.NonNull;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class MultipleSelect<W extends AbstractWidget<ExpectationPattern, W>, SELF extends MultipleSelect<W, SELF>> extends AbstractFieldImpl<ExpectationPattern, W, Set<String>, SELF> implements
		Clear<W, Set<String>, SELF>,
		ColorCheckable<W, Set<String>, String, SELF>,
		PlaceholderCheckable<W, Set<String>, String, SELF>,
		ReadOnlyCheckable<W, Set<String>, Boolean, SELF>,
		ValueCheckable<W, Set<String>, SELF>,
		DrillDownSupportCheckable<W, Set<String>, Boolean, SELF>,
		RequiredCheckable<W, Set<String>, String, SELF>,
		MaxInputCheckable<W, Set<String>, Integer, SELF>,
		DropDownWidthCheckable<W, Set<String>, SELF> {

	protected final String MENU_OPTIONS = "div[class^='ant-select-dropdown MultipleSelectField__dropDownMenu']";

	private final String title;

	public MultipleSelect(W widget, String title) {
		super(widget, title, PlatformIdentifier.TITLE);
		this.title = title;
	}

	@Override
	public FieldType fieldType() {
		return PlatformFieldType.MULTIPLE_SELECT;
	}

	@Override
	public Set<String> getValue() {
		return StepReport.read(this, () -> {
			List<String> list = element()
					.shouldBe(Condition.exist, widget().getExpectations().getTimeout())
					.$$("div[data-test-field-multipleselect-current-item=\"true\"]").texts();
			return new HashSet<>(list);
		});
	}


	@Override
	public SELF setValue(Set<String> value) {
		Allure.step(message("field.choose", getFieldIdentifier()), step -> {
			StepReport.value(value);
			clear();
			addValue(value);
		});
		return (SELF) this;
	}

	protected SelenideElement parentElement() {
		return widget().element();
	}

	@Override
	public SELF checkPlaceholder(Consumer<String> expectedPlaceholder) {
		Allure.step(message("field.placeholder", getFieldIdentifier()), step -> {
			String actualPlaceholder = element()
					.$("div[class=\"ant-select-selection__placeholder\"]")
					.shouldBe(Condition.visible, widget().getExpectations().getTimeout())
					.text();
			expectedPlaceholder.accept(actualPlaceholder);
		});
		return (SELF) this;
	}

	public SELF addValue(@NonNull Set<String> values) {
		Allure.step(message("field.choose", getFieldIdentifier()), step -> {
			StepReport.value(values);

			values.forEach(value -> {
				boolean doesNotExist = !openList()
						.is(Condition.visible, widget().getExpectations().getTimeout());
				if (doesNotExist) {
					element().click();
				}
				if (!isOptionSelected(value)) {
					getOption(value)
							.shouldBe(Condition.enabled, widget().getExpectations().getTimeout())
							.click();
				}
				$("body").sendKeys(Keys.ESCAPE);
				openList()
						.is(Condition.hidden, widget().getExpectations().getTimeout());
			});
		});
		return (SELF) this;
	}

	protected Boolean isOptionSelected(String option) {
		return Boolean.parseBoolean(getOption(option).getAttribute("aria-selected"));
	}

	protected Set<String> getOptions() {
		return Allure.step(message("field.options", getFieldIdentifier()), step -> {
			element().click();
			return new HashSet<>(getOptionsMultipleSelect().texts());
		});
	}

	public SELF checkOptions(Consumer<Set<String>> options) {
		Allure.step(message("field.checkOptions", getFieldIdentifier()), step -> {
			options.accept(getOptions());
		});
		return (SELF) this;
	}

	public SELF checkStatusOption(String name, Consumer<Boolean> isSelected) {
		Allure.step(message("field.checkOptions", getFieldIdentifier()), step -> {
			element().click();
			isSelected.accept(isOptionSelected(name));
			$("body").sendKeys(Keys.ESCAPE);
		});
		return (SELF) this;
	}

	public SELF checkStatusOptions(Map<String, Consumer<Boolean>> options) {
		Allure.step(message("field.checkOptions", getFieldIdentifier()), step -> {
			options.forEach((key, value) -> {
				element().click();
				value.accept(isOptionSelected(key));
				$("body").sendKeys(Keys.ESCAPE);
			});
		});
		return (SELF) this;
	}

	@Override
	public SelenideElement dropDownOption() {
		return openList().$(By.tagName("li"));
	}

	protected SelenideElement getOption(String nameRadio) {
		return getOptionsMultipleSelect().find(Condition.match("check action name: " + nameRadio, b -> b.getText().equals(nameRadio)));
	}

	/**
	 * The drop-down list that is open now: antd keeps the closed list of a field in the page hidden, so the first list of
	 * the page can be the list of another field
	 */
	protected SelenideElement openList() {
		return $$(MENU_OPTIONS).findBy(Condition.visible);
	}

	protected ElementsCollection getOptionsMultipleSelect() {
		return openList()
				.shouldBe(Condition.exist, widget().getExpectations().getTimeout())
				.shouldBe(Condition.visible, widget().getExpectations().getTimeout())
				.$$(By.tagName("li"));
	}

	@Override
	public SELF clear() {
		StepReport.service(message("field.clear", getFieldIdentifier()), () -> {
			var timeout = widget().getExpectations().getTimeout();
			ElementsCollection removeButtons = element()
					.shouldBe(Condition.exist, timeout)
					.$$("[data-test-field-multipleselect-item-clear='true']");
			int remaining = removeButtons.size();
			while (remaining > 0) {
				removeButtons.first().click();
				removeButtons.shouldHave(CollectionCondition.sizeLessThan(remaining), timeout);
				remaining = removeButtons.size();
			}
			$("body").sendKeys(Keys.ESCAPE);
		});
		return (SELF) this;
	}
}
