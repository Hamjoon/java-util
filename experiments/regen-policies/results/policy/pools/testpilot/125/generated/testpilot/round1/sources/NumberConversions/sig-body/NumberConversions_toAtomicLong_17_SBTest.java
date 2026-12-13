package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicLong(Object, Converter)}.
 */
public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct conversion from a Long value – no Converter needed.
        AtomicLong fromLong = NumberConversions.toAtomicLong(123L, null);
        assertEquals("AtomicLong should contain the same long value as the source Long", 123L, fromLong.get());

        // 2. Conversion from a numeric String – the method parses the string itself.
        AtomicLong fromString = NumberConversions.toAtomicLong("456", null);
        assertEquals("AtomicLong should contain the parsed long value from the String", 456L, fromString.get());

        // 3. Conversion of an arbitrary object using a supplied Converter.
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock is programmed to return 789L when asked to convert the custom object to Long.
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(789L);

        AtomicLong fromCustom = NumberConversions.toAtomicLong(customObject, mockConverter);
        assertEquals("AtomicLong should contain the long value supplied by the Converter", 789L, fromCustom.get());

        // Verify that the Converter was actually invoked for the custom object.
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
