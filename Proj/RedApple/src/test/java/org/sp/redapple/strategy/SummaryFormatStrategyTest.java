package org.sp.redapple.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sp.redapple.model.ElementType;
import org.sp.redapple.model.QualityGrade;
import org.sp.redapple.visitor.FarmSummary;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SummaryFormatStrategyTest {

    private SummaryFormatRegistry registry;
    private FarmSummary sampleSummary;

    @BeforeEach
    void setUp() {
        JsonMapper mapper = JsonMapper.builder().build();
        registry = new SummaryFormatRegistry(List.of(
            new JsonSummaryStrategy(mapper),
            new PlainTextSummaryStrategy(),
            new CsvSummaryStrategy()
        ));

        sampleSummary = new FarmSummary(
            1L,
            "RedApple \"Prime\" Valley",
            ElementType.FARM,
            2,
            4,
            10,
            12.5,
            6.4,
            420.75,
            12,
            5,
            7.25,
            8,
            3,
            91.5,
            Map.of(QualityGrade.A, 6, QualityGrade.B, 3, QualityGrade.C, 1)
        );
    }

    @Test
    void defaultsToJsonWhenFormatIsBlankOrNull() {
        FormattedSummary formatted = registry.format(sampleSummary, null);

        assertThat(formatted.mediaType()).isEqualTo("application/json");
        assertThat(formatted.body())
            .contains("\"rootType\" : \"FARM\"")
            .contains("\"totalHarvestKg\" : 420.75")
            .contains("\"averageQualityScore\" : 91.5");
    }

    @Test
    void formatsPlainTextSummaryCaseInsensitively() {
        FormattedSummary formatted = registry.format(sampleSummary, "TEXT");

        assertThat(formatted.mediaType()).isEqualTo("text/plain");
        assertThat(formatted.body())
            .contains("=== RedApple Summary: RedApple \"Prime\" Valley (FARM) ===")
            .contains("Orchards:           2 (total area: 12.50 ha)")
            .contains("Total Harvest:      420.75 kg (12 picks)")
            .contains("Avg Quality Score:  91.50 (A=6, B=3, C=1)");
    }

    @Test
    void formatsCsvWithEscapedQuotes() {
        FormattedSummary formatted = registry.format(sampleSummary, "csv");

        assertThat(formatted.mediaType()).isEqualTo("text/csv");
        String[] lines = formatted.body().split("\n");
        assertThat(lines).hasSize(2);
        assertThat(lines[0]).startsWith("rootId,rootName,rootType,orchards,totalAreaHectares");
        assertThat(lines[1]).contains("\"RedApple \"\"Prime\"\" Valley\"")
            .contains(",12.50,4,10,6.40,420.75,12,5,7.25,8,3,91.50,6,3,1");
    }

    @Test
    void rejectsUnsupportedFormat() {
        assertThatThrownBy(() -> registry.resolve("xml"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("xml");
    }
}
