package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 */
public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a Character – should return the Unicode
        //    code point as a float without invoking the Converter.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        float fromChar = CharacterConversions.toFloat('A', mockConverter);
        assertEquals("Character 'A' should be converted to its code point 65.0f",
                65.0f, fromChar, 0.00001f);
        // No interaction with the mock – conversion handled internally.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Direct conversion from a Number – should simply cast to float.
        // -----------------------------------------------------------------
        float fromNumber = CharacterConversions.toFloat(12.5, mockConverter);
        assertEquals("Number 12.5 should be converted to 12.5f", 12.5f, fromNumber, 0.00001f);
        // Still no interaction with the mock.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 3. Fallback conversion via the supplied Converter.
        //    When the source object is not directly convertible, the method
        //    should delegate to Converter.convert(Object, Class<T>).
        // -----------------------------------------------------------------
        String source = "3.14";
        Mockito.when(mockConverter.convert(source, Float.class)).thenReturn(3.14f);

        float fromFallback = CharacterConversions.toFloat(source, mockConverter);
        assertEquals("Fallback conversion should return the value supplied by the mock",
                3.14f, fromFallback, 0.00001f);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Float.class);
    }
}
