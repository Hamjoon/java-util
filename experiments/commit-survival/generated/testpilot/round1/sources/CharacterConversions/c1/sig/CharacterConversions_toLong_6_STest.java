package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toLong(Object, Converter)}.
 */
public class CharacterConversions_toLong_6_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of a Character – the method should return the
        //    numeric Unicode value of the character without invoking the
        //    supplied Converter.
        // -----------------------------------------------------------------
        char ch = 'Z';
        long expectedCharValue = (long) ch; // Unicode code point of 'Z' is 90
        long actualCharValue = CharacterConversions.toLong(ch, null);
        assertEquals("Character conversion should yield its Unicode code point",
                     expectedCharValue, actualCharValue);

        // Verify that a Converter is *not* consulted when the source is a Character.
        Converter unusedConverter = Mockito.mock(Converter.class);
        long actualCharValueWithConverter = CharacterConversions.toLong(ch, unusedConverter);
        assertEquals("Character conversion should ignore the Converter",
                     expectedCharValue, actualCharValueWithConverter);
        // No interaction with the mock is expected.
        Mockito.verifyZeroInteractions(unusedConverter);

        // -----------------------------------------------------------------
        // 2. Conversion of a numeric String – the method should delegate to the
        //    provided Converter because a String is not a primitive numeric type.
        // -----------------------------------------------------------------
        String numericString = "12345";
        Converter mockConverter = Mockito.mock(Converter.class);
        // Configure the mock to return the expected Long value when asked.
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(12345L);

        long actualStringValue = CharacterConversions.toLong(numericString, mockConverter);
        assertEquals("String conversion should be delegated to the Converter",
                     12345L, actualStringValue);

        // Verify that the Converter was called exactly once with the correct arguments.
        Mockito.verify(mockConverter).convert(numericString, Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
