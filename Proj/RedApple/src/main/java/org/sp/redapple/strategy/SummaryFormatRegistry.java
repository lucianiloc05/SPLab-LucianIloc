package org.sp.redapple.strategy;

import org.sp.redapple.visitor.FarmSummary;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Strategy Context that resolves and executes the requested {@link SummaryFormatStrategy}.
 */
@Component
public class SummaryFormatRegistry {

    private static final String DEFAULT_FORMAT = "json";

    private final Map<String, SummaryFormatStrategy> strategies;

    public SummaryFormatRegistry(List<SummaryFormatStrategy> strategyBeans) {
        Map<String, SummaryFormatStrategy> map = new LinkedHashMap<>();
        for (SummaryFormatStrategy strategy : strategyBeans) {
            String key = strategy.formatKey().toLowerCase(Locale.ROOT);
            if (map.putIfAbsent(key, strategy) != null) {
                throw new IllegalStateException("Duplicate summary format strategy registered for key: " + key);
            }
        }
        this.strategies = Collections.unmodifiableMap(map);
    }

    public SummaryFormatStrategy resolve(String format) {
        String key = (format == null || format.isBlank())
            ? DEFAULT_FORMAT
            : format.trim().toLowerCase(Locale.ROOT);

        SummaryFormatStrategy strategy = strategies.get(key);
        if (strategy == null) {
            throw new IllegalArgumentException(
                "Unsupported summary format '" + format + "'. Supported formats: " + strategies.keySet()
            );
        }
        return strategy;
    }

    public FormattedSummary format(FarmSummary summary, String format) {
        SummaryFormatStrategy strategy = resolve(format);
        return new FormattedSummary(strategy.mediaType(), strategy.format(summary));
    }

    public Set<String> supportedFormats() {
        return strategies.keySet();
    }
}
