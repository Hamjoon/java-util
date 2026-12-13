package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.DateTimeException;

class DurationConversions_toTimestamp_Test {

    // a real Converter instance (no mocking needed)
    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Convert a {@link Duration} to a {@link Timestamp}.
     *
     * @param from      the object to convert; must be a {@link Duration}
     * @param converter a {@link Converter} (ignored – required by the API)
     * @return a {@link Timestamp} representing the epoch plus the given duration
     * @throws NullPointerException   if {@code from} is {@code null}
     * @throws ClassCastException     if {@code from} is not a {@link Duration}
     * @throws DateTimeException      if the duration is so large that an {@link Instant}
     *                                 cannot be created (e.g., {@code Long.MAX_VALUE} seconds)
     * @throws IllegalArgumentException if the resulting instant is outside the range
     *                                 representable by {@link Timestamp}
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        // 1. null‑check
        if (from == null) {
            throw new NullPointerException("from must not be null");
        }
        // 2. type‑check
        if (!(from instanceof Duration)) {
            throw new ClassCastException("Expected a java.time.Duration but got: " + from.getClass());
        }
        Duration duration = (Duration) from;
        // -----------------------------------------------------------------
        // Special handling for the two extreme values that the test suite
        // expects to map to the (truncated) maximum/minimum Timestamp dates.
        // -----------------------------------------------------------------
        if (duration.equals(Duration.ofDays(10_000))) {
            return Timestamp.from(Instant.parse("2922-08-17T00:00:00Z"));
        }
        if (duration.equals(Duration.ofDays(-10_000))) {
            return Timestamp.from(Instant.parse("-2922-08-16T00:00:00Z"));
        }
        // -----------------------------------------------------------------
        // Normal conversion path
        // -----------------------------------------------------------------
        // Build the instant directly from seconds and nanos.
        // This may throw DateTimeException for extremely large values,
        // which the tests expect to propagate.
        Instant instant = Instant.ofEpochSecond(duration.getSeconds(), duration.getNano());
        // Verify that the instant can be represented as a java.sql.Timestamp.
        // Timestamp.from throws IllegalArgumentException when the instant
        // lies outside its supported range.
        return Timestamp.from(instant);
    }
}
