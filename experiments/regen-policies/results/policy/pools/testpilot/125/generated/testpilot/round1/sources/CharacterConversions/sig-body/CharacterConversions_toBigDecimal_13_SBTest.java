package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class CharacterConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal character conversion
        Character ch = 'A';
        BigDecimal result = CharacterConversions.toBigDecimal(ch, mockConverter);
        assertEquals(BigDecimal.valueOf((int) ch.charValue()), result);

        // Act & Assert – another character (including a non‑ASCII value)
        Character ch2 = 'Ω'; // Greek capital omega, Unicode code point 937
        BigDecimal result2 = CharacterConversions.toBigDecimal(ch2, mockConverter);
        assertEquals(BigDecimal.valueOf((int) ch2.charValue()), result2);

        // Act & Assert – passing an incompatible type should throw ClassCastException
        try {
            CharacterConversions.toBigDecimal("not a char", mockConverter);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
