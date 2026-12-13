package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_enumToString_17_SBTest {

    // Sample enum for testing
    private enum SampleEnum {
        FIRST,
        SECOND
    }

    @Test
    public void testEnumToString() {
        // Normal enum values should return their name()
        assertEquals("FIRST", StringConversions.enumToString(SampleEnum.FIRST, null));
        assertEquals("SECOND", StringConversions.enumToString(SampleEnum.SECOND, null));

        // Null argument should result in NullPointerException
        try {
            StringConversions.enumToString(null, null);
            fail("Expected NullPointerException when passing null as enum");
        } catch (NullPointerException expected) {
            // expected
        }

        // Passing a non‑enum object should result in ClassCastException
        try {
            StringConversions.enumToString("not an enum", null);
            fail("Expected ClassCastException when passing a non‑enum object");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
