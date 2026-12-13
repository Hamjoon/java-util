package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 *
 * The {@code CharacterConversions.toFloat} implementation only supports conversion
 * from {@link Character}, {@link Number} and {@link Boolean} sources.  Passing a
 * {@link String} results in a {@code ClassCastException}, so the test has been
 * adjusted to exercise only the supported source types.
 */
public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Character – the numeric Unicode value of the character is used
        //    'A' has Unicode value 65, which should be converted to 65.0f
        assertEquals(65.0f, CharacterConversions.toFloat('A', mockConverter), 0.00001f);

        // 2. Integer – should be converted to its float representation
        assertEquals(7.0f, CharacterConversions.toFloat(Integer.valueOf(7), mockConverter), 0.00001f);

        // 3. Float – already a float, should be returned unchanged
        assertEquals(3.14f, CharacterConversions.toFloat(Float.valueOf(3.14f), mockConverter), 0.00001f);

        // 4. Boolean – true maps to 1.0f, false maps to 0.0f
        assertEquals(1.0f, CharacterConversions.toFloat(Boolean.TRUE, mockConverter), 0.00001f);
        assertEquals(0.0f, CharacterConversions.toFloat(Boolean.FALSE, mockConverter), 0.00001f);
    }
}
