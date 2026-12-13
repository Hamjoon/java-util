package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toByte_3_SBTest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (the method under test ignores it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a Character value
        byte result = CharacterConversions.toByte(Character.valueOf('A'), mockConverter);

        // Assert – the byte value should be the ASCII code of 'A' (65)
        assertEquals((byte) 65, result);

        // Act & Assert – passing an incompatible type should throw ClassCastException
        try {
            CharacterConversions.toByte("B", mockConverter);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
