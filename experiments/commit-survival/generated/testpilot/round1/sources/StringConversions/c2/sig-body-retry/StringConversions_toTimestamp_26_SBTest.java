package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.util.Date;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link StringConversions#toTimestamp(Object, Converter)}.
 */
public class StringConversions_toTimestamp_26_SBTest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * requirements of {@link StringConversions#toTimestamp(Object, Converter)}.
     * The stub only provides an empty options map; all other methods are
     * irrelevant for the timestamp conversion tests.
     */
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        public <T> T convert(Object source, Class<T> target) {
            // Not used in these tests.
            return null;
        }

        @Override
        public Map<String, Object> getOptions() {
            // Return an empty options map – the conversion logic treats a null
            // or empty map the same way.
            return Collections.emptyMap();
        }

        // If the real Converter interface contains additional default methods,
        // they will be inherited automatically; no further implementation is needed.
    };

    @Test
    public void testToTimestamp() {
        // 1. Null input should return null (converter may be non‑null)
        assertNull("Null source must produce null Timestamp",
                StringConversions.toTimestamp(null, STUB_CONVERTER));

        // 2. Passing a Timestamp should return an equal Timestamp (same instant)
        Timestamp srcTs = new Timestamp(1622548800123L);
        Timestamp resultTs = StringConversions.toTimestamp(srcTs, STUB_CONVERTER);
        assertEquals("Timestamp input should be returned unchanged", srcTs, resultTs);

        // 3. java.util.Date conversion
        Date srcDate = new Date(1622548800456L);
        Timestamp expectedFromDate = new Timestamp(srcDate.getTime());
        assertEquals("Date should be converted to Timestamp with same epoch millis",
                expectedFromDate,
                StringConversions.toTimestamp(srcDate, STUB_CONVERTER));

        // 4. java.time.Instant conversion
        Instant srcInstant = Instant.ofEpochMilli(1622548800789L);
        Timestamp expectedFromInstant = new Timestamp(srcInstant.toEpochMilli());
        assertEquals("Instant should be converted to Timestamp with same epoch millis",
                expectedFromInstant,
                StringConversions.toTimestamp(srcInstant, STUB_CONVERTER));

        // 5. Long (epoch millis) conversion
        Long srcLong = 1622548800999L;
        Timestamp expectedFromLong = new Timestamp(srcLong);
        assertEquals("Long epoch millis should be converted to Timestamp",
                expectedFromLong,
                StringConversions.toTimestamp(srcLong, STUB_CONVERTER));

        // 6. ISO‑8601 String conversion
        String isoString = "2021-06-01T12:00:00.123Z";
        Instant parsedInstant = Instant.parse(isoString);
        Timestamp expectedFromString = new Timestamp(parsedInstant.toEpochMilli());
        assertEquals("ISO‑8601 String should be parsed to Timestamp",
                expectedFromString,
                StringConversions.toTimestamp(isoString, STUB_CONVERTER));
    }
}
