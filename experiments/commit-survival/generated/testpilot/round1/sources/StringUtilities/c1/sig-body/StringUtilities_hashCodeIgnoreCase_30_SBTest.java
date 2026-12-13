package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // The method must be case‑insensitive – different case strings yield the same hash
        String mixedCase = "HelloWorld";
        String lowerCase = "helloworld";
        assertEquals(StringUtilities.hashCodeIgnoreCase(mixedCase),
                     StringUtilities.hashCodeIgnoreCase(lowerCase));

        // Verify the algorithm matches the documented implementation
        int manual = 0;
        for (int i = 0; i < mixedCase.length(); i++) {
            manual = 31 * manual + Character.toLowerCase(mixedCase.charAt(i));
        }
        assertEquals(manual, StringUtilities.hashCodeIgnoreCase(mixedCase));

        // Different strings should (very likely) produce different hash codes
        String s1 = "abc";
        String s2 = "abd";
        assertNotEquals(StringUtilities.hashCodeIgnoreCase(s1),
                        StringUtilities.hashCodeIgnoreCase(s2));
    }
}
