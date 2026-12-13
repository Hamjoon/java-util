package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLong(Object, Converter)}.
 */
public class NumberConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // Create a mock Converter that will be used only for non‑Number inputs.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define behaviour for a String that can be parsed to a long.
        Mockito.when(mockConverter.convert("12345", Long.class)).thenReturn(12345L);
        // Define behaviour for an arbitrary object that the mock should not be asked to convert.
        Object unsupported = new Object();

        // 1. Direct Number conversion – the mock should NOT be invoked.
        Integer intValue = 42;
        long resultFromInt = NumberConversions.toLong(intValue, mockConverter);
        assertThat("Integer should be converted directly to long", resultFromInt, is(42L));
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // 2. String conversion – the mock SHOULD be invoked and return the stubbed value.
        String numericString = "12345";
        long resultFromString = NumberConversions.toLong(numericString, mockConverter);
        assertThat("String should be converted via the mock Converter", resultFromString, is(12345L));
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("12345", Long.class);

        // 3. Null input – should return 0L and not call the converter.
        long resultFromNull = NumberConversions.toLong(null, mockConverter);
        assertThat("Null should be treated as 0L", resultFromNull, is(0L));
        Mockito.verify(mockConverter, Mockito.never()).convert(null, Long.class);

        // 4. Unsupported type – the method is expected to throw an IllegalArgumentException.
        try {
            NumberConversions.toLong(unsupported, mockConverter);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(), containsString("cannot be converted to long"));
        }

        // Verify no further interactions with the mock.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
