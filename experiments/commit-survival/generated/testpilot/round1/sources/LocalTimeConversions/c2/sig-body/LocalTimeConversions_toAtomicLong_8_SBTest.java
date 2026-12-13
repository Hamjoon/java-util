package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that knows how to turn a String into a Long
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Long.class)).thenReturn(123L);

        // Act – convert a String that requires the Converter
        AtomicLong atomicFromString = LocalTimeConversions.toAtomicLong("123", converter);

        // Assert – the result should contain the long value supplied by the mock
        assertNotNull("AtomicLong should not be null", atomicFromString);
        assertEquals("AtomicLong should contain the converted value", 123L, atomicFromString.get());

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(converter).convert("123", Long.class);

        // Act – convert a Long directly (no conversion needed, Converter should not be called)
        AtomicLong atomicFromLong = LocalTimeConversions.toAtomicLong(456L, converter);

        // Assert – the AtomicLong should wrap the original long value
        assertNotNull("AtomicLong should not be null", atomicFromLong);
        assertEquals("AtomicLong should contain the original long value", 456L, atomicFromLong.get());

        // Verify that no additional interactions with the mock occurred after the first conversion
        Mockito.verifyNoMoreInteractions(converter);
    }
}
