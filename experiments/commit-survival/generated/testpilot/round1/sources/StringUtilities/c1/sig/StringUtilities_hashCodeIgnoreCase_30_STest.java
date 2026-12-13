package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_hashCodeIgnoreCase_30_STest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Same string, same case
        assertEquals("simple".hashCode(), StringUtilities.hashCodeIgnoreCase("simple"));

        // Same letters, different case – should produce identical hash codes
        assertEquals("simple".hashCode(), StringUtilities.hashCodeIgnoreCase("SIMPLE"));
        assertEquals("simple".hashCode(), StringUtilities.hashCodeIgnoreCase("Simple"));
        assertEquals("simple".hashCode(), StringUtilities.hashCodeIgnoreCase("sImPlE"));

        // Empty string – hash code of empty string is 0
        assertEquals("".hashCode(), StringUtilities.hashCodeIgnoreCase(""));

        // Null input – defined contract returns 0 (consistent with empty string handling)
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Different strings should (very likely) have different hash codes when case‑insensitive
        assertNotEquals(StringUtilities.hashCodeIgnoreCase("abc"), StringUtilities.hashCodeIgnoreCase("def"));

        // Verify that the implementation is equivalent to hashing the upper‑cased version
        String mixed = "CaSeInSeNsItIvE";
        int expected = mixed.toUpperCase().hashCode();
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(mixed));
    }
}
