package com.xzymon.sylar.service;

import com.xzymon.sylar.constants.CmcProcessingMaiorPhase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
// dedykowany, kontrolowany zestaw faz - niezależny od produkcyjnego application.properties.
// spacja wokół jednego '|' jest celowa: weryfikuje też .map(String::trim) w @PostConstruct
@TestPropertySource(properties = "cmc.processing.activated.maior.phases=recognize raw png | rename png|read chart")
class ExtractCandlesBufferedImageCmcProcessingService_ActivatedMaiorPhasesTest {

	@Autowired
	private ExtractCandlesBufferedImageCmcProcessingService service;

	@Test
	void activatedMaiorPhasesParsedFromProperty() {
		assertNotNull(service.activatedMaiorPhases);
		assertEquals(
				Set.of(
						CmcProcessingMaiorPhase.RECOGNIZE_RAW_PNG,
						CmcProcessingMaiorPhase.RENAME_PNG,
						CmcProcessingMaiorPhase.READ_CHART
				),
				service.activatedMaiorPhases
		);
	}
}
