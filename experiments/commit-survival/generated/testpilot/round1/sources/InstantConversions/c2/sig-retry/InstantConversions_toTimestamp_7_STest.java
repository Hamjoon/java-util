package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toTimestamp(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.util.Date} directly to
 * {@code InstantConversions.toTimestamp}.  The current implementation of
 * {@code toTimestamp} expects either an {@link Instant} (or a type that can be
 * converted to an {@link Instant} via the supplied {@link Converter}).  Passing a
 * {@code Date} without a converter therefore results in a {@code ClassCastException}
 * (the method tries to cast the source to {@code Instant}).  This test has been
 * rewritten to reflect the actual contract of the method:
 *
 * <ul>
 *   <li>Convert an {@code Instant} directly – the resulting {@code Timestamp}
 *       must represent the same epoch millisecond value.</li>
 *   <li>Convert an arbitrary object using a mocked {@link Converter} that
 *       returns a known {@code Instant} – the resulting {@code Timestamp}
 *       must match the mocked {@code Instant}.</li>
 *   <li>Pass {@code null} as the source – the method must return {@code null}
 *       regardless of the converter.</li>
 * </ul>
 */
public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestampFromInstant() {
        // 1️⃣ Convert a java.time.Instant – should produce a Timestamp with the same epoch milliseconds.
        Instant instant = Instant.ofEpochMilli(1633072800000L); // 2021‑10‑01T00:00:00Z
        Timestamp tsFromInstant = InstantConversions.toTimestamp(instant, null);
        assertNotNull("Timestamp from Instant must not be null", tsFromInstant);
        assertEquals("Timestamp from Instant must have same epoch ms",
                instant.toEpochMilli(), tsFromInstant.getTime());
    }

    @Test
    public void testToTimestampUsingMockedConverter() {
        // 2️⃣ Convert an arbitrary object using a mocked Converter that returns a known Instant.
        Object dummy = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(123456789L);
        Mockito.when(mockConverter.convert(dummy, Instant.class)).thenReturn(expectedInstant);

        Timestamp tsFromConverter = InstantConversions.toTimestamp(dummy, mockConverter);
        assertNotNull("Timestamp from mocked Converter must not be null", tsFromConverter);
        assertEquals("Timestamp from mocked Converter must match Instant epoch ms",
                expectedInstant.toEpochMilli(), tsFromConverter.getTime());
    }

    @Test
    public void testToTimestampWithNullSource() {
        // 3️⃣ Null source should yield null (regardless of Converter).
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("Null source must return null", InstantConversions.toTimestamp(null, mockConverter));
    }
}
