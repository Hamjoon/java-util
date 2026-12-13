package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toTimestamp(Object, Converter)}.
 */
public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // 1️⃣ Convert a java.util.Date – should produce a Timestamp with the same epoch milliseconds.
        Date date = new Date(1633072800000L); // 2021‑10‑01T00:00:00Z
        Timestamp tsFromDate = InstantConversions.toTimestamp(date, null);
        assertNotNull("Timestamp from Date must not be null", tsFromDate);
        assertEquals("Timestamp from Date must have same epoch ms", date.getTime(), tsFromDate.getTime());

        // 2️⃣ Convert an arbitrary object using a mocked Converter that returns a known Instant.
        Object dummy = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(123456789L);
        Mockito.when(mockConverter.convert(dummy, Instant.class)).thenReturn(expectedInstant);

        Timestamp tsFromConverter = InstantConversions.toTimestamp(dummy, mockConverter);
        assertNotNull("Timestamp from mocked Converter must not be null", tsFromConverter);
        assertEquals("Timestamp from mocked Converter must match Instant epoch ms",
                expectedInstant.toEpochMilli(), tsFromConverter.getTime());

        // 3️⃣ Null source should yield null (regardless of Converter).
        assertNull("Null source must return null", InstantConversions.toTimestamp(null, mockConverter));
    }
}
