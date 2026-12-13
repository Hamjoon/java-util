package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toDouble_8_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter (the method under test does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – valid Character input
        double resultA = CharacterConversions.toDouble(Character.valueOf('A'), mockConverter);
        assertEquals(65.0, resultA, 0.0);

        // Act & Assert – valid primitive char (autoboxed to Character)
        double resultZ = CharacterConversions.toDouble('Z', mockConverter);
        assertEquals(90.0, resultZ, 0.0);

        // Act & Assert – invalid type should throw ClassCastException
        try {
            CharacterConversions.toDouble("not a char", mockConverter);
            fail("Expected ClassCastException when passing a non‑char object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
