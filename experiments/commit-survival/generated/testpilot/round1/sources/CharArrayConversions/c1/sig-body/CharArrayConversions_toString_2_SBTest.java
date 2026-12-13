package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharArrayConversions_toString_2_SBTest {

    @Test
    public void testToString() {
        // Normal conversion from char[] to String
        char[] helloChars = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(helloChars, null);
        assertEquals("hello", result);

        // Null input should result in NullPointerException (new String(null) throws NPE)
        try {
            CharArrayConversions.toString(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Wrong type input should result in ClassCastException
        try {
            CharArrayConversions.toString("not a char array", null);
            fail("Expected ClassCastException for non‑char[] input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
