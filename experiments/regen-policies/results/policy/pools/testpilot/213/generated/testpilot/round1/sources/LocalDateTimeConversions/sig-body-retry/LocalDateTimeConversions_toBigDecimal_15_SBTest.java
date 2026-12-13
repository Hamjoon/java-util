package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link LocalDateTimeConversions#toBigDecimal(LocalDateTime, Converter)}.
 * <p>
 * The original test passed {@code null} as the {@link Converter} argument which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}.
 * This version supplies a minimal stub implementation of {@link Converter} that satisfies the
 * contract required by the conversion method.
 */
public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    /** Minimal stub that satisfies the {@link Converter} contract used by the conversion method. */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Options getOptions() {
            // No options are needed for this conversion; returning {@code null} is acceptable.
            return null;
        }

        @Override
        public Object convert(Object source, Class<?> targetClass) {
            // This stub is never invoked by {@code LocalDateTimeConversions.toBigDecimal},
            // but the method must be present to satisfy the interface.
            throw new UnsupportedOperationException("Not used in this test");
        }
    };

    @Test
    public void testToBigDecimal() {
        // Force a deterministic default time‑zone for the conversion
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        // A LocalDateTime with a non‑zero nanosecond component
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 123_456_789);

        // Call the method under test using the dummy converter
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(ldt, DUMMY_CONVERTER);

        // Expected Instant using UTC (the default zone we forced above)
        Instant expectedInstant = ldt.toInstant(ZoneOffset.UTC);

        // Expected BigDecimal: seconds + nanos / 1_000_000_000
        BigDecimal expected = new BigDecimal(expectedInstant.getEpochSecond())
                .add(new BigDecimal(expectedInstant.getNano()).movePointLeft(9));

        // Use compareTo to ignore possible scale differences
        assertTrue("BigDecimal conversion of LocalDateTime should match the Instant representation",
                expected.compareTo(actual) == 0);
    }
}
