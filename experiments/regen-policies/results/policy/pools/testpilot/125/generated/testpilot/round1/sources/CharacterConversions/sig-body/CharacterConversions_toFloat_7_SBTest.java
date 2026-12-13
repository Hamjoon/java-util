package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 */
public class CharacterConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – valid Character conversion
        Character ch = 'Z'; // Unicode code point 90
        float result = CharacterConversions.toFloat(ch, mockConverter);
        assertEquals((float) ch.charValue(), result, 0.0f);

        // Act & Assert – invalid type should cause a ClassCastException
        try {
            CharacterConversions.toFloat(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException when converting a non‑Character object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
