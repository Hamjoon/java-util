package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // 1. Convert a LocalDateTime to Timestamp
        // -------------------------------------------------
        // Mock Converter – the conversion logic for LocalDateTime should not delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5, 123_000_000); // 123 ms
        Timestamp tsFromLdt = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);

        // Expected epoch‑millis based on the system default zone
        long expectedMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals("Timestamp milliseconds should match LocalDateTime conversion",
                expectedMillis, tsFromLdt.getTime());

        // Nanos part should be preserved (Timestamp stores nanos, not just millis)
        assertEquals("Timestamp nanos should match LocalDateTime nanos",
                ldt.getNano(), tsFromLdt.getNanos());

        // The mock converter must not have been used for this conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 2. Pass an existing java.sql.Timestamp – should be returned unchanged
        // -------------------------------------------------
        Timestamp originalTs = new Timestamp(1_234_567_890L);
        originalTs.setNanos(987_654_321);
        Timestamp tsFromTimestamp = LocalDateTimeConversions.toTimestamp(originalTs, mockConverter);
        assertSame("When a Timestamp is supplied, the same instance should be returned",
                originalTs, tsFromTimestamp);
        // Still no interaction with the mock
        Mockito.verifyZeroInteractions(mockConverter);

        // -------------------------------------------------
        // 3. Null input should yield null output
        // -------------------------------------------------
        assertNull("Null input must produce null output",
                LocalDateTimeConversions.toTimestamp(null, mockConverter));
    }
}
