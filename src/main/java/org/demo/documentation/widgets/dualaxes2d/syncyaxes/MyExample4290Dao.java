package org.demo.documentation.widgets.dualaxes2d.syncyaxes;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.cxbox.core.controller.param.QueryParameters;
import org.cxbox.core.crudma.bc.BusinessComponent;
import org.cxbox.core.dao.AnySourceBaseDAO;
import org.cxbox.core.dao.impl.AbstractAnySourceBaseDAO;
import org.demo.documentation.widgets.dualaxes2d.data.MyEntity4280;
import org.demo.documentation.widgets.dualaxes2d.data.MyEntity4280Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MyExample4290Dao extends AbstractAnySourceBaseDAO<MyExample4290DTO> implements
		AnySourceBaseDAO<MyExample4290DTO> {

	private final MyEntity4280Repository repository;

	@Override
	public String getId(final MyExample4290DTO entity) {
		return entity.getId();
	}

	@Override
	public void setId(final String id, final MyExample4290DTO entity) {
		entity.setId(id);
	}

	@Override
	public MyExample4290DTO getByIdIgnoringFirstLevelCache(final BusinessComponent bc) {
		return getStats().stream().filter(s -> Objects.equals(s.getId(), bc.getId())).findFirst().orElse(null);
	}

	@Override
	public void delete(final BusinessComponent bc) {
		throw new IllegalStateException();
	}

	@Override
	public Page<MyExample4290DTO> getList(final BusinessComponent bc, final QueryParameters queryParameters) {
		return new PageImpl<>(getStats());
	}

	@Override
	public MyExample4290DTO update(BusinessComponent bc, MyExample4290DTO entity) {
		throw new IllegalStateException();
	}

	@Override
	public MyExample4290DTO create(final BusinessComponent bc, final MyExample4290DTO entity) {
		throw new IllegalStateException();
	}

	// --8<-- [start:getStats]
	@NonNull
	private List<MyExample4290DTO> getStats() {
		Map<Long, Long> totals = repository.findAll().stream()
				.collect(Collectors.groupingBy(MyEntity4280::getMonth, Collectors.summingLong(MyEntity4280::getSum)));
		long average = Math.round(totals.values().stream().mapToLong(Long::longValue).average().orElse(0));
		return totals.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> {
					MyExample4290DTO dto = new MyExample4290DTO()
							.setMonth(monthName(entry.getKey()))
							.setSum(entry.getValue())
							.setAverage(average);
					dto.setId(entry.getKey().toString());
					return dto;
				}).toList();
	}
	// --8<-- [end:getStats]

	private static String monthName(Long month) {
		return Month.of(month.intValue()).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
	}

}
