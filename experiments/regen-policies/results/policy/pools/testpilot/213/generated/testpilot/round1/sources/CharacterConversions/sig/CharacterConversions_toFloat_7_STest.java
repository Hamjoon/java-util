package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 */
public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various source types that should be converted to a float correctly

        // 1. Character – the numeric Unicode value of the character is used
        assertEquals(65.0f, CharacterConversions.toFloat('A', mockConverter), 0.00001f);

        // 2. String that can be parsed as a floating‑point number
        assertEquals(123.45f, CharacterConversions.toFloat("123.45", mockConverter), 0.00001f);

        // 3. Integer – should be converted to its float representation
        assertEquals(7.0f, CharacterConversions.toFloat(Integer.valueOf(7), mockConverter), 0.00001f);

        // 4. Float – already a float, should be returned unchanged
        assertEquals(3.14f, CharacterConversions.toFloat(Float.valueOf(3.14f), mockConverter), 0.00001f);
    }
}
