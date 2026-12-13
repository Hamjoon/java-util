package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toLong_6_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (not used by the current implementation)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – valid Character inputs
        assertEquals(90L, CharacterConversions.toLong('Z', converter));
        assertEquals(97L, CharacterConversions.toLong(Character.valueOf('a'), converter));

        // Act & Assert – invalid type should result in ClassCastException
        try {
            CharacterConversions.toLong(Integer.valueOf(5), converter);
            fail("Expected ClassCastException for non‑character input");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Act & Assert – null input should result in NullPointerException
        try {
            CharacterConversions.toLong(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
