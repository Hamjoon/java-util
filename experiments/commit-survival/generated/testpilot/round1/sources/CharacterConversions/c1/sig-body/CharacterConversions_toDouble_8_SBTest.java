package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toDouble_8_SBTest {

    @Test
    public void testToDouble() {
        // Normal conversion: a Character should be converted to its numeric Unicode value as a double
        Character chA = 'A'; // Unicode 65
        double expectedA = (double) chA.charValue();
        double actualA = CharacterConversions.toDouble(chA, null);
        assertEquals("Conversion of 'A' should yield its Unicode value as double", expectedA, actualA, 0.0);

        Character chZero = '0'; // Unicode 48
        double expectedZero = (double) chZero.charValue();
        double actualZero = CharacterConversions.toDouble(chZero, null);
        assertEquals("Conversion of '0' should yield its Unicode value as double", expectedZero, actualZero, 0.0);

        // Edge case: passing a non‑Character should result in a ClassCastException
        try {
            CharacterConversions.toDouble(Integer.valueOf(123), null);
            fail("Expected ClassCastException when converting a non‑Character object");
        } catch (ClassCastException e) {
            // Expected exception
        }

        // Edge case: passing null as the source object should throw a NullPointerException
        try {
            CharacterConversions.toDouble(null, null);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
