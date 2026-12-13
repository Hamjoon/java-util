package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBDUTest {

    @Test
    public void testHashCode() {
        // Empty sets must have identical hash codes
        CaseInsensitiveSet<String> empty1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> empty2 = new CaseInsensitiveSet<>();
        assertEquals("Empty sets should have the same hashCode", empty1.hashCode(), empty2.hashCode());

        // Sets with the same elements (ignoring case) must produce the same hash code
        CaseInsensitiveSet<String> setA = new CaseInsensitiveSet<>();
        setA.add("Hello");
        setA.add("World");

        CaseInsensitiveSet<String> setB = new CaseInsensitiveSet<>();
        setB.add("hello");   // different case
        setB.add("WORLD");   // different case

        int hashA = setA.hashCode();
        int hashB = setB.hashCode();
        assertEquals("Sets with case‑insensitive equal elements should have identical hashCode", hashA, hashB);

        // Adding a new element must change the hash code
        int hashBefore = setA.hashCode();
        setA.add("NewElement");
        int hashAfter = setA.hashCode();
        assertNotEquals("Hash code should change after modifying the set", hashBefore, hashAfter);

        // Removing an element must also affect the hash code
        int hashBeforeRemoval = setA.hashCode();
        setA.remove("hello"); // removal is case‑insensitive
        int hashAfterRemoval = setA.hashCode();
        assertNotEquals("Hash code should change after removing an element", hashBeforeRemoval, hashAfterRemoval);
    }
}
