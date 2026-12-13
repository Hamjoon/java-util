package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toLong(Object, Converter)}.
 */
public class InstantConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // 1️⃣  Instant → long (epoch‑millis) – the primary responsibility of the method.
        Instant now = Instant.now();
        long expected = now.toEpochMilli();
        long actual = InstantConversions.toLong(now, null);
        assertEquals("Instant should be converted to its epoch‑millis value", expected, actual);

        // 2️⃣  Non‑Instant value – the method should delegate to the supplied Converter.
        //    We mock a Converter that knows how to turn a numeric String into a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "123456789";
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(123456789L);

        long delegated = InstantConversions.toLong(numericString, mockConverter);
        assertEquals("String numeric value should be delegated to the Converter", 123456789L, delegated);

        // 3️⃣  Null input – the method should return 0L (the default for a missing value).
        long nullResult = InstantConversions.toLong(null, null);
        assertEquals("Null input should be converted to 0L", 0L, nullResult);
    }
}
