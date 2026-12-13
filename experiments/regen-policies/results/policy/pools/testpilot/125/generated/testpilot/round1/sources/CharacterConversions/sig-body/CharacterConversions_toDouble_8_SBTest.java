package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toDouble_8_SBTest {

    @Test
    public void testToDouble() {
        // Valid Character input – should return the Unicode code point as a double
        double resultA = CharacterConversions.toDouble('A', null);
        assertEquals(65.0, resultA, 0.0);

        double resultZero = CharacterConversions.toDouble('0', null);
        assertEquals(48.0, resultZero, 0.0);

        // Null input – the implementation casts the object to char, which throws NPE
        try {
            CharacterConversions.toDouble(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // Invalid type – casting a non‑Character to char should throw ClassCastException
        try {
            CharacterConversions.toDouble(Integer.valueOf(5), null);
            fail("Expected ClassCastException for non‑Character input");
        } catch (ClassCastException expected) {
            // expected behavior
        }
    }
}
