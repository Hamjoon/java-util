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

        // 2. Convert a Number instance – no Converter needed.
        AtomicLong fromNumber = StringConversions.toAtomicLong(Integer.valueOf(456), null);
        assertEquals(456L, fromNumber.get());

        // 3. Convert a null reference – should yield 0.
        AtomicLong fromNull = StringConversions.toAtomicLong(null, null);
        assertEquals(0L, fromNull.get());

        // 4. Convert a custom object using a mocked Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        // The mock is programmed to return 789L when asked to convert the custom object to Long.
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(789L);

        AtomicLong fromCustom = StringConversions.toAtomicLong(customObject, mockConverter);
        assertEquals(789L, fromCustom.get());

        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
