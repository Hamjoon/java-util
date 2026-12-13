package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SUTest {

    @Test
    public void testHashCode() {
        // Empty set should have hash code 0 (as defined by Set contract)
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("Empty set hashCode should be 0", 0, empty.hashCode());

        // Two sets with the same elements in different insertion order must have identical hash codes
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);

        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setB.add(3);
        setB.add(2);
        setB.add(1);

        int hashA = setA.hashCode();
        int hashB = setB.hashCode();

        assertEquals("Sets with identical elements must have the same hashCode", hashA, hashB);

        // Changing the content must change the hash code
        setB.remove(2);
        int hashBModified = setB.hashCode();
        assertNotEquals("Hash code must change when the set content changes", hashA, hashBModified);

        // Adding the same element again should not affect hash code (set semantics)
        int hashBefore = setA.hashCode();
        setA.add(1); // duplicate
        assertEquals("Adding a duplicate element must not change hashCode", hashBefore, setA.hashCode());
    }
}
