package org.demo.documentation.widgets.dualaxes2d.syncyaxes;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.cxbox.api.data.dto.DataResponseDTO;

@Getter
@Setter
@NoArgsConstructor
@Accessors(chain = true)
public class MyExample4290DTO extends DataResponseDTO {

	private String month;

	private Long sum;

	private Long average;

}
