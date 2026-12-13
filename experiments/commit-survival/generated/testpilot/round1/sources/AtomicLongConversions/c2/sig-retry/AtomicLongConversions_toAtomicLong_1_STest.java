package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Null input should return null
        assertNull(AtomicLongConversions.toAtomicLong(null, null));

        // 2. Input already an AtomicLong should be returned unchanged
        AtomicLong original = new AtomicLong(123L);
        AtomicLong resultFromAtomic = AtomicLongConversions.toAtomicLong(original, null);
        assertSame("Should return the same AtomicLong instance", original, resultFromAtomic);

        // 3. Numeric input (Long) should be converted to a new AtomicLong with same value
        Long longValue = 456L;
        AtomicLong resultFromLong = AtomicLongConversions.toAtomicLong(longValue, null);
        assertNotNull(resultFromLong);
        assertEquals("AtomicLong value should match Long input", longValue.longValue(), resultFromLong.get());

        // 4. String numeric input should be parsed correctly via a Converter
        String numericString = "789";
        // Mock a Converter that can turn the numeric String into a Number
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(numericString, Number.class)).thenReturn(Long.valueOf(numericString));
        AtomicLong resultFromString = AtomicLongConversions.toAtomicLong(numericString, stringConverter);
        assertNotNull(resultFromString);
        assertEquals("AtomicLong value should match numeric String input", 789L, resultFromString.get());
        // Verify that the converter was used for the String case
        Mockito.verify(stringConverter, Mockito.times(1)).convert(numericString, Number.class);

        // 5. Non‑standard object should be delegated to the Converter
        class CustomObj { }
        CustomObj custom = new CustomObj();

        // Mock a Converter that knows how to turn CustomObj into a Number (42)
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Number.class)).thenReturn(42L);

        AtomicLong resultFromCustom = AtomicLongConversions.toAtomicLong(custom, mockConverter);
        assertNotNull(resultFromCustom);
        assertEquals("AtomicLong value should be the number supplied by the Converter", 42L, resultFromCustom.get());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Number.class);
    }
}
