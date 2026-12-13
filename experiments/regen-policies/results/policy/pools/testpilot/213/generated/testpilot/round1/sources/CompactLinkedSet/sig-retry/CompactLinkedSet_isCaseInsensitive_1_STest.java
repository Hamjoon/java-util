package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class CompactLinkedSet_isCaseInsensitive_1_STest {

    @Test
    public void testIsCaseInsensitive() {
        // The current implementation of CompactLinkedSet defaults to
        // case‑insensitive behaviour, therefore the default instance must
        // report true for isCaseInsensitive().
        CompactLinkedSet<String> defaultSet = new CompactLinkedSet<>();
        assertTrue("A newly created CompactLinkedSet should be case‑insensitive",
                defaultSet.isCaseInsensitive());

        // Some library versions expose a protected constructor that accepts a
        // boolean flag indicating whether the set should be case‑insensitive.
        // If that constructor exists we verify that the flag is honoured for
        // both true and false values.
        try {
            @SuppressWarnings("unchecked")
            Constructor<CompactLinkedSet> ctor =
                    (Constructor<CompactLinkedSet>) CompactLinkedSet.class.getDeclaredConstructor(boolean.class);
            ctor.setAccessible(true);

            // case‑insensitive flag = true  → should return true
            CompactLinkedSet<String> ciTrue = (CompactLinkedSet<String>) ctor.newInstance(true);
            assertTrue("CompactLinkedSet created with case‑insensitive flag true must return true",
                    ciTrue.isCaseInsensitive());

            // case‑insensitive flag = false → should return false
            CompactLinkedSet<String> ciFalse = (CompactLinkedSet<String>) ctor.newInstance(false);
            assertFalse("CompactLinkedSet created with case‑insensitive flag false must return false",
                    ciFalse.isCaseInsensitive());

        } catch (NoSuchMethodException ignored) {
            // The constructor is not present in this library version – the test
            // still validates the default (case‑insensitive) behaviour.
        } catch (Exception e) {
            fail("Unexpected exception while constructing a CompactLinkedSet with a case‑insensitivity flag: " + e);
        }
    }
}
