package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DeepEquals_deepEquals_2_SBDTest {

    /** Simple POJO with a deliberately broken {@code equals} implementation. */
    private static class Foo {
        private final int value;

        Foo(int value) {
            this.value = value;
        }

        // Always returns false to force DeepEquals to rely on field‑by‑field comparison
        @Override
        public boolean equals(Object obj) {
            return false;
        }
    }

    @Test
    public void testDeepEquals() {
        // -----------------------------------------------------------------
        // 1. String‑to‑Number matching controlled by ALLOW_STRINGS_TO_MATCH_NUMBERS
        // -----------------------------------------------------------------
        Map<String, Object> optsStringNumber = new HashMap<>();
        optsStringNumber.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.TRUE);
        assertTrue("String \"10\" should match Integer 10 when option is true",
                DeepEquals.deepEquals("10", 10, optsStringNumber));

        // same map, but now disable the option
        optsStringNumber.put(DeepEquals.ALLOW_STRINGS_TO_MATCH_NUMBERS, Boolean.FALSE);
        assertFalse("String \"10\" should NOT match Integer 10 when option is false",
                DeepEquals.deepEquals("10", 10, optsStringNumber));

        // -----------------------------------------------------------------
        // 2. Ignoring custom equals implementations via IGNORE_CUSTOM_EQUALS
        // -----------------------------------------------------------------
        Foo fooA = new Foo(42);
        Foo fooB = new Foo(42);

        // Without any ignore option DeepEquals should fall back to Foo.equals() → false
        Map<String, Object> optsNoIgnore = new HashMap<>();
        assertFalse("Custom equals that always returns false should cause deepEquals to be false",
                DeepEquals.deepEquals(fooA, fooB, optsNoIgnore));

        // With IGNORE_CUSTOM_EQUALS set to a set containing Foo.class, DeepEquals must ignore Foo's custom equals
        Map<String, Object> optsIgnoreAll = new HashMap<>();
        Set<Class<?>> ignoreSet = Collections.singleton(Foo.class);
        optsIgnoreAll.put(DeepEquals.IGNORE_CUSTOM_EQUALS, ignoreSet);
        assertTrue("When ignoring custom equals for Foo, two Foo instances with same field should be equal",
                DeepEquals.deepEquals(fooA, fooB, optsIgnoreAll));
    }
}
