package org.sp.redapple.strategy;

import lombok.RequiredArgsConstructor;
import org.sp.redapple.visitor.FarmSummary;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class JsonSummaryStrategy implements SummaryFormatStrategy {

    private final ObjectMapper objectMapper;

    @Override
    public String formatKey() {
        return "json";
    }

    @Override
    public String mediaType() {
        return MediaType.APPLICATION_JSON_VALUE;
    }

    @Override
    public String format(FarmSummary summary) {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(summary);
    }
}
