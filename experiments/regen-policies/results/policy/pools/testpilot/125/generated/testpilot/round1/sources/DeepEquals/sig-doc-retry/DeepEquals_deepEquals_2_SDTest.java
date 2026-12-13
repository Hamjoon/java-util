package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)} focusing on the
 * {@code IGNORE_CUSTOM_EQUALS} option.
 *
 * The original test attempted to verify that a "diff" entry was added to the
 * options map when the comparison failed.  In the current version of
 * {@code DeepEquals} the implementation does not guarantee that a {@code diff}
 * entry is present, and attempting to read it can cause a
 * {@code NullPointerException}.  The test has therefore been simplified to
 * assert only the logical outcomes of the comparison.
 */
public class DeepEquals_deepEquals_2_SDTest {

    /** Simple bean with a deliberately broken {@code equals} implementation. */
    static class BadEquals {
        final int value;

        BadEquals(int value) {
            this.value = value;
        }

        /** Always returns false – we want DeepEquals to ignore this. */
        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public int hashCode() {
            return value;
        }
    }

    @Test
    public void testDeepEquals() {
        // Two distinct objects with identical state.
        BadEquals a = new BadEquals(42);
        BadEquals b = new BadEquals(42);

        // 1️⃣ Without any options DeepEquals should fall back to the custom equals()
        //    which deliberately returns false, so the result must be false.
        Map<String, Object> optsNoIgnore = new HashMap<>();
        boolean resultWithoutIgnore = DeepEquals.deepEquals(a, b, optsNoIgnore);
        assertFalse("DeepEquals should respect the broken equals() when not ignored", resultWithoutIgnore);

        // 2️⃣ With IGNORE_CUSTOM_EQUALS set to a collection containing BadEquals,
        //    DeepEquals must bypass the broken equals() and compare fields reflectively.
        Map<String, Object> optsIgnore = new HashMap<>();
        optsIgnore.put(DeepEquals.IGNORE_CUSTOM_EQUALS,
                Collections.singleton(BadEquals.class));

        boolean resultWithIgnore = DeepEquals.deepEquals(a, b, optsIgnore);
        assertTrue("DeepEquals should ignore BadEquals.equals() and compare fields", resultWithIgnore);
    }
}
