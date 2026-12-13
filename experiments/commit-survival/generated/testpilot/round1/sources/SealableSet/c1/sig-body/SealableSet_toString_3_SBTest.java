package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableSet#toString()} implementation.
 */
public class SealableSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a SealableSet and populate it with known values.
        SealableSet<String> set = new SealableSet<>();
        set.add("apple");
        set.add("banana");

        // Verify the string representation contains both elements and follows Set's format.
        String beforeSeal = set.toString();
        assertThat(beforeSeal, Matchers.allOf(
                Matchers.startsWith("["),
                Matchers.endsWith("]"),
                Matchers.containsString("apple"),
                Matchers.containsString("banana")
        ));

        // Seal the set and ensure the string representation is unchanged.
        set.seal();
        String afterSeal = set.toString();
        assertEquals("toString() should be unchanged after sealing", beforeSeal, afterSeal);
    }
}
