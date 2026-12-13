package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 */
public class NumberConversions_toInstant_29_STest {

    @Test
    public void testToInstant() {
        // 1. Passing an Instant should return the same instance.
        Instant now = Instant.now();
        Instant fromInstant = NumberConversions.toInstant(now, null);
        assertSame("Instant input should be returned unchanged", now, fromInstant);

        // 2. Passing a java.util.Date should be converted to an Instant representing the same epoch‑millis.
        Date date = new Date(1_609_459_200_123L); // 2021‑01‑01T00:00:00.123Z
        Instant expectedFromDate = Instant.ofEpochMilli(date.getTime());
        Instant fromDate = NumberConversions.toInstant(date, null);
        assertEquals("Date should be converted to the correct Instant", expectedFromDate, fromDate);

        // 3. Passing a Long (epoch milliseconds) should be converted to the corresponding Instant.
        Long epochMillis = 1_609_459_200_123L;
        Instant fromLong = NumberConversions.toInstant(epochMillis, null);
        assertEquals("Long epoch‑millis should be converted to the correct Instant", expectedFromDate, fromLong);
    }
}
