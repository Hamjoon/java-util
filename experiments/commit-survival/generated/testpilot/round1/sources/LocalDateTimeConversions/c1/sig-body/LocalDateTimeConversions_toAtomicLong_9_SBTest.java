package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toAtomicLong_9_SBTest {

    @Test
    public void testToAtomicLong() {
        // Use a real Converter implementation (null is acceptable for simple numeric conversions)
        Converter converter = null;

        // 1. Convert a Long value – should retain the same numeric value
        AtomicLong resultFromLong = LocalDateTimeConversions.toAtomicLong(12345L, converter);
        assertNotNull("Result should not be null", resultFromLong);
        assertEquals("AtomicLong value should match the original Long", 12345L, resultFromLong.get());

        // 2. Convert a numeric String – should be parsed to the corresponding long value
        AtomicLong resultFromString = LocalDateTimeConversions.toAtomicLong("67890", converter);
        assertNotNull("Result should not be null", resultFromString);
        assertEquals("AtomicLong value should match the parsed String value", 67890L, resultFromString.get());

        // 3. Convert an Integer – should be widened to long correctly
        AtomicLong resultFromInteger = LocalDateTimeConversions.toAtomicLong(Integer.valueOf(42), converter);
        assertNotNull("Result should not be null", resultFromInteger);
        assertEquals("AtomicLong value should match the Integer value", 42L, resultFromInteger.get());

        // 4. Verify that a mocked Converter is not invoked for simple numeric types
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong resultFromMock = LocalDateTimeConversions.toAtomicLong(777L, mockConverter);
        assertNotNull("Result should not be null", resultFromMock);
        assertEquals("AtomicLong value should match the original Long when using a mock Converter", 777L, resultFromMock.get());
        // No interactions should have occurred because numeric conversion does not need the Converter
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
