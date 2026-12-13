package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharArrayConversions_toString_2_SBTest {

    @Test
    public void testToString() {
        // Normal conversion from char[] to String
        char[] helloChars = new char[]{'h', 'e', 'l', 'l', 'o'};
        String hello = CharArrayConversions.toString(helloChars, null);
        assertEquals("hello", hello);

        // Null input should result in NullPointerException (new String(null) throws NPE)
        try {
            CharArrayConversions.toString(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Passing an object that is not a char[] should cause ClassCastException
        try {
            CharArrayConversions.toString("not a char array", null);
            fail("Expected ClassCastException for non‑char[] input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
