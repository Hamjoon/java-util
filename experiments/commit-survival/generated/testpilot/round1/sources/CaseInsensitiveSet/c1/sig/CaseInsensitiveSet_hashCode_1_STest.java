package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveSet#hashCode()}.
 */
public class CaseInsensitiveSet_hashCode_1_STest {

    @Test
    public void testHashCode() {
        // Empty sets should have identical hash codes
        Set<String> empty1 = new CaseInsensitiveSet();
        Set<String> empty2 = new CaseInsensitiveSet();
        assertEquals("Empty sets must have the same hashCode", empty1.hashCode(), empty2.hashCode());

        // Sets with the same elements (ignoring case) must have identical hash codes
        Set<String> setA = new CaseInsensitiveSet();
        setA.add("Apple");
        setA.add("Banana");
        setA.add("Cherry");

        Set<String> setB = new CaseInsensitiveSet();
        setB.add("apple");   // different case
        setB.add("BANANA");  // different case
        setB.add("cHeRrY");  // different case

        assertEquals("Sets with case‑insensitive equal elements must have the same hashCode",
                setA.hashCode(), setB.hashCode());

        // Changing the content of a set must change its hash code
        int originalHash = setA.hashCode();
        setA.add("Date"); // add a new distinct element
        assertNotEquals("Hash code must change when the set content changes", originalHash, setA.hashCode());

        // Removing an element should revert the hash code to the previous value
        setA.remove("Date");
        assertEquals("Hash code after removal should match the original hash code", originalHash, setA.hashCode());

        // Two different sets (different elements) must have different hash codes (very likely)
        Set<String> setC = new CaseInsensitiveSet();
        setC.add("Apple");
        setC.add("Banana");
        // setC lacks "Cherry"
        assertNotEquals("Different sets should normally have different hash codes", setA.hashCode(), setC.hashCode());
    }
}
