package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_SBTest {

    @Test
    public void testHeadSet() {
        // Prepare a source collection with a known ordering
        NavigableSet<String> original = new ConcurrentNavigableSetNullSafe<>(
                Arrays.asList("c", "a", "b"),
                Comparator.naturalOrder());

        // ---- exclusive case ----
        NavigableSet<String> exclusiveHead = original.headSet("b", false);
        // The result should be a ConcurrentNavigableSetNullSafe instance
        assertTrue("Result should be a ConcurrentNavigableSetNullSafe",
                exclusiveHead instanceof ConcurrentNavigableSetNullSafe);
        // It must contain only the elements strictly less than "b"
        assertEquals("Exclusive headSet size", 1, exclusiveHead.size());
        assertTrue("Exclusive headSet should contain \"a\"", exclusiveHead.contains("a"));
        assertFalse("Exclusive headSet should not contain \"b\"", exclusiveHead.contains("b"));
        assertFalse("Exclusive headSet should not contain \"c\"", exclusiveHead.contains("c"));

        // ---- inclusive case ----
        NavigableSet<String> inclusiveHead = original.headSet("b", true);
        assertTrue("Result should be a ConcurrentNavigableSetNullSafe",
                inclusiveHead instanceof ConcurrentNavigableSetNullSafe);
        // It must contain elements less than or equal to "b"
        assertEquals("Inclusive headSet size", 2, inclusiveHead.size());
        assertTrue("Inclusive headSet should contain \"a\"", inclusiveHead.contains("a"));
        assertTrue("Inclusive headSet should contain \"b\"", inclusiveHead.contains("b"));
        assertFalse("Inclusive headSet should not contain \"c\"", inclusiveHead.contains("c"));

        // Verify that modifications to the head set are reflected in the original set
        inclusiveHead.add("aa");
        assertTrue("Original set should now contain \"aa\"", original.contains("aa"));
        // And removal from the head set removes from the original
        exclusiveHead.remove("a");
        assertFalse("Original set should no longer contain \"a\"", original.contains("a"));
    }
}
