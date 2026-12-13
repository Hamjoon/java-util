package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 *
 * The current implementation of {@code CharacterConversions.toFloat} only handles
 * direct conversion when the source is a {@link Character}.  For any other type
 * it delegates to the supplied {@link Converter}.  The original test attempted
 * to pass a {@link Number} directly, which caused a {@code ClassCastException}
 * because the method casts the source to {@code Character} before checking its
 * actual type.  This test now reflects the real contract:
 *
 * <ul>
 *   <li>When the source is a {@code Character}, the conversion is performed
 *       internally and the {@code Converter} is not used.</li>
 *   <li>For all other source types, the method must delegate to the
 *       {@code Converter}.</li>
 * </ul>
 */
public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testDirectCharacterConversion() {
        // 1. Direct conversion from a Character – should return the Unicode
        //    code point as a float without invoking the Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        float result = CharacterConversions.toFloat('A', mockConverter);
        assertEquals("Character 'A' should be converted to its code point 65.0f",
                65.0f, result, 0.00001f);
        // No interaction with the mock – conversion handled internally.
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testFallbackConversionForNumber() {
        // 2. When the source is a Number (e.g., Integer), the method should
        //    delegate to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer source = 12; // any Number that is not a Character
        Mockito.when(mockConverter.convert(source, Float.class)).thenReturn(12.0f);

        float result = CharacterConversions.toFloat(source, mockConverter);
        assertEquals("Fallback conversion for Number should return the value supplied by the mock",
                12.0f, result, 0.00001f);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Float.class);
    }

    @Test
    public void testFallbackConversionForString() {
        // 3. Fallback conversion via the supplied Converter for a non‑numeric,
        //    non‑Character source (e.g., a String).
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "3.14";
        Mockito.when(mockConverter.convert(source, Float.class)).thenReturn(3.14f);

        float result = CharacterConversions.toFloat(source, mockConverter);
        assertEquals("Fallback conversion for String should return the value supplied by the mock",
                3.14f, result, 0.00001f);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Float.class);
    }
}
