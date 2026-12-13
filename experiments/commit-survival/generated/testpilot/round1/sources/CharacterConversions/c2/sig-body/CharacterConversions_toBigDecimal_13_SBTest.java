package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class CharacterConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Normal conversion – uppercase letter
        Character ch = 'A';
        BigDecimal result = CharacterConversions.toBigDecimal(ch, null);
        assertEquals(BigDecimal.valueOf((int) ch.charValue()), result);

        // Normal conversion – digit character, using a mocked Converter (not used by the method)
        Character ch2 = '0';
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal result2 = CharacterConversions.toBigDecimal(ch2, mockConverter);
        assertEquals(BigDecimal.valueOf((int) ch2.charValue()), result2);

        // Verify that a non‑character argument causes a ClassCastException
        try {
            CharacterConversions.toBigDecimal("not a char", null);
            fail("Expected ClassCastException when passing a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
