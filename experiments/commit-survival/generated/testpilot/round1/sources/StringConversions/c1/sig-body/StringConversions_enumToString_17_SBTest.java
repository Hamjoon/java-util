package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_enumToString_17_SBTest {

    // Sample enum for testing
    private enum SampleEnum {
        FIRST,
        SECOND,
        THIRD
    }

    @Test
    public void testEnumToString() {
        // Verify that enumToString returns the enum constant name
        String result = StringConversions.enumToString(SampleEnum.SECOND, null);
        assertEquals("SECOND", result);

        // Verify that enumToString works for another constant
        assertEquals("FIRST", StringConversions.enumToString(SampleEnum.FIRST, null));

        // Verify that passing a non‑enum object results in a ClassCastException
        try {
            StringConversions.enumToString("not an enum", null);
            fail("Expected ClassCastException when passing a non‑enum object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Verify that passing null throws a NullPointerException (due to cast)
        try {
            StringConversions.enumToString(null, null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
