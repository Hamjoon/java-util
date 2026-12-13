package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SBDUTest {

    @Test
    public void testEquals() {
        // Both null – should be true
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // One null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "abc"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("abc", null));

        // Same reference – should be true
        CharSequence sameRef = "xyz";
        assertTrue("Same reference should be equal", StringUtilities.equals(sameRef, sameRef));

        // Identical strings – true
        assertTrue("Identical strings should be equal", StringUtilities.equals("hello", "hello"));

        // Different CharSequence implementations – true
        CharSequence sb = new StringBuilder("builder");
        CharSequence sbuf = new StringBuffer("builder");
        assertTrue("StringBuilder vs StringBuffer with same content should be equal",
                StringUtilities.equals(sb, sbuf));

        // String vs StringBuilder – true
        assertTrue("String vs StringBuilder with same content should be equal",
                StringUtilities.equals("charSeq", new StringBuilder("charSeq")));

        // Length mismatch – false
        assertFalse("Different lengths should be false",
                StringUtilities.equals("short", "longer"));

        // Case sensitivity – false
        assertFalse("Case‑sensitive comparison should detect difference",
                StringUtilities.equals("Case", "case"));

        // Verify step‑wise comparison works for large content
        CharSequence large1 = new StringBuilder("a".repeat(1000) + "Z");
        CharSequence large2 = new StringBuilder("a".repeat(1000) + "Z");
        assertTrue("Large identical CharSequences should be equal", StringUtilities.equals(large1, large2));

        // Verify mismatch in large content
        CharSequence largeDiff = new StringBuilder("a".repeat(999) + "Y");
        assertFalse("Large differing CharSequences should be false", StringUtilities.equals(large1, largeDiff));
    }
}
