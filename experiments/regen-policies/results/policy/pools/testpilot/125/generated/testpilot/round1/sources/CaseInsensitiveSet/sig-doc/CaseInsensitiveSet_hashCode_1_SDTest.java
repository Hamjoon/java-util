package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveSet#hashCode()}.
 */
public class CaseInsensitiveSet_hashCode_1_SDTest {

    @Test
    public void testHashCode() {
        // Create two CaseInsensitiveSet instances with the same logical elements
        // but different character case.
        CaseInsensitiveSet setA = new CaseInsensitiveSet();
        setA.add("Hello");
        setA.add("World");
        setA.add(42);               // non‑String element, should be treated normally

        CaseInsensitiveSet setB = new CaseInsensitiveSet();
        setB.add("hello");          // different case, should be considered equal to "Hello"
        setB.add("WORLD");          // different case, should be considered equal to "World"
        setB.add(42);               // same non‑String element

        // The hash codes must be equal because the sets are logically equal.
        assertEquals("Hash codes of case‑insensitive sets with equivalent elements should match",
                     setA.hashCode(), setB.hashCode());

        // A regular HashSet with case‑sensitive strings should produce a different hash code.
        Set<String> regularSet = new HashSet<>();
        regularSet.add("Hello");
        regularSet.add("World");
        // regularSet does not contain the Integer, so its hash code must differ.
        assertNotEquals("Hash code of a regular HashSet should differ from the case‑insensitive set",
                        setA.hashCode(), regularSet.hashCode());

        // Verify that modifying the set changes its hash code.
        int originalHash = setA.hashCode();
        setA.add("NewElement");
        assertNotEquals("Hash code should change after adding a new element", originalHash, setA.hashCode());

        // Verify that removing an element restores the original hash code.
        setA.remove("NewElement");
        assertEquals("Hash code should revert after removing the added element", originalHash, setA.hashCode());
    }
}
