package core.element.widget.list.filter.header.filtration.filter;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import core.element.widget.list.HeaderColumn;
import core.element.widget.list.ListWidget;
import core.element.widget.list.filter.header.modal.Calendar;
import core.element.widget.list.rows.PlatformRows;
import core.element.widget.list.rows.row.PlatformRow;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Keys;

/**
 * Range filter of a date column filled by the copy button: the first field is set by hand, the {@code >} button
 * copies its value into the second one. The value is the first date already formatted for the field
 * ({@link Calendar#formattedDate}, {@link Calendar#formattedDateTime}, {@link Calendar#formattedDateTimeWithSecond}).
 */
@Slf4j
public class RangeCopyFilter<
		WIDGET extends ListWidget<WIDGET, ROWS, ROW>,
		ROWS extends PlatformRows<ROWS, WIDGET, ROW>,
		ROW extends PlatformRow<ROW, ROWS, WIDGET>,
		PARENT extends HeaderColumn<WIDGET, ROWS, ROW>,
		SELF extends RangeCopyFilter<WIDGET, ROWS, ROW, PARENT, SELF>
		> extends AbstractFilter<WIDGET, ROWS, ROW, String, PARENT, SELF> {

	private static final String COPY_START_TO_END = "i.anticon-right";

	private static final String END_FIELD = "input[data-test-filter-popup-end-value=\"true\"]";

	public RangeCopyFilter(WIDGET widget, PARENT parent, String from) {
		super(widget, parent, from);
	}

	@Override
	public SELF filter(String from) {
		clickFilterIcon();
		Calendar.setDateField(from);
		SelenideElement copy = getFormFilter().$(COPY_START_TO_END).closest("button");
		SelenideElement end = getFormFilter().$(END_FIELD);
		// setting the first date opens the calendar of the second one: it covers the second field and the buttons
		end.shouldBe(Condition.exist, timeout()).sendKeys(Keys.ESCAPE);
		copy.shouldBe(Condition.enabled, timeout()).click();
		String value = end.getValue();
		if (value == null || value.isBlank()) {
			// setting the first date opens the calendar of the second one, the first click only closes it
			copy.shouldBe(Condition.enabled, timeout()).click();
		}
		end.shouldHave(Condition.attributeMatching("value", ".+"), timeout());
		return self();
	}

	private java.time.Duration timeout() {
		return getWidget().getExpectations().getTimeout();
	}

}
