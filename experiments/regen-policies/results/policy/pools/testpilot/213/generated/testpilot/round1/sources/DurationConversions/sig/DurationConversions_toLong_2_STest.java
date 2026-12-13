package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DurationConversions#toLong(Object, Converter)}.
 */
public class DurationConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // 1. Direct numeric conversion
        assertEquals(42L, DurationConversions.toLong(42, null));
        assertEquals(123L, DurationConversions.toLong(123L, null));
        assertEquals(7L, DurationConversions.toLong(7.9f, null)); // float truncated to long

        // 2. java.time.Duration conversion (to milliseconds)
        assertEquals(10_000L, DurationConversions.toLong(Duration.ofSeconds(10), null));
        assertEquals(120_000L, DurationConversions.toLong(Duration.ofMinutes(2), null));
        assertEquals(3_600_000L, DurationConversions.toLong(Duration.ofHours(1), null));

        // 3. String with time‑unit suffixes
        assertEquals(5_000L, DurationConversions.toLong("5s", null));      // seconds
        assertEquals(123L, DurationConversions.toLong("123ms", null));    // milliseconds
        assertEquals(2_000L, DurationConversions.toLong("2s", null));     // seconds again
        assertEquals(60_000L, DurationConversions.toLong("1m", null));    // minutes
        assertEquals(3_600_000L, DurationConversions.toLong("1h", null)); // hours
        assertEquals(86_400_000L, DurationConversions.toLong("1d", null)); // days

        // 4. Null input should yield 0
        assertEquals(0L, DurationConversions.toLong(null, null));

        // 5. Fallback to a supplied Converter when the value cannot be handled directly
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("unhandled", Long.class)).thenReturn(777L);
        assertEquals(777L, DurationConversions.toLong("unhandled", mockConverter));
        Mockito.verify(mockConverter).convert("unhandled", Long.class);
    }
}
