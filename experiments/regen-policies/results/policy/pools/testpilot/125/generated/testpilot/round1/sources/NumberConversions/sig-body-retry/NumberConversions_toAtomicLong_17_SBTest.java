package com.cedarsoftware.util.convert;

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

        // 2. Conversion from a numeric String – use a Converter because the implementation
        //    does not parse strings itself.
        Object stringSource = "456";
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(stringSource, Long.class)).thenReturn(456L);

        AtomicLong fromString = NumberConversions.toAtomicLong(stringSource, stringConverter);
        assertEquals("AtomicLong should contain the parsed long value from the String", 456L, fromString.get());

        // Verify that the Converter was actually invoked for the String source.
        Mockito.verify(stringConverter).convert(stringSource, Long.class);

        // 3. Conversion of an arbitrary object using a supplied Converter.
        Object customObject = new Object();
        Converter customConverter = Mockito.mock(Converter.class);
        // The mock is programmed to return 789L when asked to convert the custom object to Long.
        Mockito.when(customConverter.convert(customObject, Long.class)).thenReturn(789L);

        AtomicLong fromCustom = NumberConversions.toAtomicLong(customObject, customConverter);
        assertEquals("AtomicLong should contain the long value supplied by the Converter", 789L, fromCustom.get());

        // Verify that the Converter was actually invoked for the custom object.
        Mockito.verify(customConverter).convert(customObject, Long.class);
    }
}
