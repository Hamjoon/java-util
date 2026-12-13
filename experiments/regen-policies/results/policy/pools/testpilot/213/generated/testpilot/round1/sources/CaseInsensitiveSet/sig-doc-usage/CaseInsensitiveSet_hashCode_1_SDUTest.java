package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveSet#hashCode()}.
 */
public class CaseInsensitiveSet_hashCode_1_SDUTest {

    @Test
    public void testHashCode() {
        // Create two sets that contain the same logical strings but with different cases.
        Set<String> setA = new CaseInsensitiveSet<>();
        Set<String> setB = new CaseInsensitiveSet<>();

        setA.add("Apple");
        setA.add("Banana");
        setA.add("Cherry");

        setB.add("apple");   // lower‑case
        setB.add("BANANA");  // upper‑case
        setB.add("cHeRrY");  // mixed case

        // The sets should be equal because the implementation is case‑insensitive.
        assertEquals("CaseInsensitiveSet should consider strings equal irrespective of case", setA, setB);

        // Their hash codes must also be equal, as required by the contract of hashCode().
        assertEquals("Hash codes must be equal for equal CaseInsensitiveSet instances", setA.hashCode(), setB.hashCode());

        // Verify that hashCode is stable across multiple invocations.
        int firstHash = setA.hashCode();
        int secondHash = setA.hashCode();
        assertEquals("hashCode should be stable across calls", firstHash, secondHash);

        // Changing the content should change the hash code.
        setA.add("Date");
        assertNotEquals("Hash code should change when the set content changes", firstHash, setA.hashCode());

        // Non‑string elements should behave like a normal Set (case‑insensitivity does not apply).
        Set<Object> mixedSet1 = new CaseInsensitiveSet<>();
        Set<Object> mixedSet2 = new CaseInsensitiveSet<>();

        mixedSet1.add(42);
        mixedSet1.add("Foo");

        mixedSet2.add(42);
        mixedSet2.add("foo"); // case‑different string, should be considered equal

        assertEquals("Mixed sets should be equal", mixedSet1, mixedSet2);
        assertEquals("Mixed sets should have identical hash codes", mixedSet1.hashCode(), mixedSet2.hashCode());
    }
}
