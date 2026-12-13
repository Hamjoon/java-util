package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // Values that should be interpreted as true
        Object[] trueValues = new Object[] {
                (char) 1, // numeric 1 as char
                't', 'T',
                '1',
                'y', 'Y'
        };
        for (Object val : trueValues) {
            assertTrue("Expected true for value: " + val,
                    CharacterConversions.toBoolean(val, null));
        }

        // Values that should be interpreted as false
        Object[] falseValues = new Object[] {
                (char) 0,
                (char) 2,
                'f', 'F',
                '0',
                'n', 'N',
                'a', 'Z', ' '
        };
        for (Object val : falseValues) {
            assertFalse("Expected false for value: " + val,
                    CharacterConversions.toBoolean(val, null));
        }

        // Passing a non‑character object should result in a ClassCastException
        try {
            CharacterConversions.toBoolean("t", null);
            fail("Expected ClassCastException when passing a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
