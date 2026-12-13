package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // same reference -> true
        String same = "CaseTest";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // equal ignoring case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("MiXeD", "mixed"));

        // different length -> false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertFalse(StringUtilities.equalsIgnoreCase("abcd", "abcde"));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase("nonNull", null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "nonNull"));

        // same length but different characters -> false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
        assertFalse(StringUtilities.equalsIgnoreCase("Java", "Jive"));

        // non‑String CharSequence (StringBuilder) -> true/false cases
        CharSequence sb1 = new StringBuilder("StringBuilder");
        CharSequence sb2 = new StringBuilder("stringbuilder");
        CharSequence sb3 = new StringBuilder("StringBuild");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));
        assertFalse(StringUtilities.equalsIgnoreCase(sb1, sb3));
    }
}
