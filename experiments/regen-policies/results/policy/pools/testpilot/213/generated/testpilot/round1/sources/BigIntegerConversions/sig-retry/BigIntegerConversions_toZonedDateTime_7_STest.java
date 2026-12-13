package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.mockito.Mockito.*;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known epoch‑millisecond value wrapped in a BigInteger.
        long epochMilli = 1_622_548_800_123L; // 2021‑06‑01T12:00:00.123Z
        BigInteger source = BigInteger.valueOf(epochMilli);

        // Expected ZonedDateTime using the system default zone (the implementation
        // of toZonedDateTime is expected to interpret the number as epoch‑milliseconds).
        ZonedDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault());

        // The conversion routine expects a non‑null Converter because it calls
        // converter.getOptions().  We provide a minimal mock that returns null for
        // getOptions() – the conversion logic does not need any options for this case.
        Converter converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(null);

        // Act – invoke the conversion method.
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(source, converter);

        // Assert – the conversion should succeed and produce an equivalent instant and zone.
        assertNotNull("Resulting ZonedDateTime must not be null", actual);
        assertEquals("Instant values differ", expected.toInstant(), actual.toInstant());
        assertEquals("ZoneIds differ", expected.getZone(), actual.getZone());
    }
}
