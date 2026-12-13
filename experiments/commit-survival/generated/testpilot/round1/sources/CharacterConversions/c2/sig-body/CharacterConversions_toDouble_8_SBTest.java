package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toDouble_8_SBTest {

    @Test
    public void testToDouble() {
        // Normal conversion: a Character should be converted to its numeric Unicode value as a double
        Character chA = 'A'; // Unicode 65
        double resultA = CharacterConversions.toDouble(chA, null);
        assertEquals(65.0, resultA, 0.0);

        // Another character test
        Character chCtrl = '\u0001'; // Unicode 1
        double resultCtrl = CharacterConversions.toDouble(chCtrl, null);
        assertEquals(1.0, resultCtrl, 0.0);

        // Passing a non‑Character should result in a ClassCastException
        try {
            CharacterConversions.toDouble("not a char", null);
            fail("Expected ClassCastException when converting a non‑Character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
