package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicLong(Object, Converter)}.
 */
public class StringConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Convert a numeric String – no Converter needed.
        AtomicLong fromString = StringConversions.toAtomicLong("123", null);
        assertEquals(123L, fromString.get());

        // 2. Convert a null reference – should yield 0.
        AtomicLong fromNull = StringConversions.toAtomicLong(null, null);
        assertEquals(0L, fromNull.get());

        // 3. Convert a Number instance using a mocked Converter.
        Converter numberConverter = Mockito.mock(Converter.class);
        Integer numberInput = Integer.valueOf(456);
        // The mock is programmed to return 456L when asked to convert the Integer to Long.
        Mockito.when(numberConverter.convert(numberInput, Long.class)).thenReturn(456L);

        AtomicLong fromNumber = StringConversions.toAtomicLong(numberInput, numberConverter);
        assertEquals(456L, fromNumber.get());
        Mockito.verify(numberConverter).convert(numberInput, Long.class);

        // 4. Convert a custom object using a mocked Converter.
        Converter customConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        // The mock is programmed to return 789L when asked to convert the custom object to Long.
        Mockito.when(customConverter.convert(customObject, Long.class)).thenReturn(789L);

        AtomicLong fromCustom = StringConversions.toAtomicLong(customObject, customConverter);
        assertEquals(789L, fromCustom.get());
        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(customConverter).convert(customObject, Long.class);
    }
}
