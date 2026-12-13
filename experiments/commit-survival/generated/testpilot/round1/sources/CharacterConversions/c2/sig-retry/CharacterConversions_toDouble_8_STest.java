package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toDouble_8_STest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter (the implementation of toDouble does not rely on it for simple types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various supported input types
        // Character is converted to its Unicode code point (e.g., '5' -> 53.0)
        assertEquals(53.0, CharacterConversions.toDouble('5', mockConverter), 0.0);
        assertEquals(3.14, CharacterConversions.toDouble("3.14", mockConverter), 0.000001);
        assertEquals(7.0, CharacterConversions.toDouble(Integer.valueOf(7), mockConverter), 0.0);
        assertEquals(-2.5, CharacterConversions.toDouble("-2.5", mockConverter), 0.000001);
        assertEquals(0.0, CharacterConversions.toDouble(null, mockConverter), 0.0);

        // Act & Assert – unsupported type should throw IllegalArgumentException
        try {
            CharacterConversions.toDouble(new Object(), mockConverter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
