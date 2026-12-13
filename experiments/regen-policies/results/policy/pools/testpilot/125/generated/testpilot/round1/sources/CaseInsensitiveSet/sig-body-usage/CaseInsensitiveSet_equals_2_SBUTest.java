package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link CaseInsensitiveSet#equals(Object)}.
 */
public class CaseInsensitiveSet_equals_2_SBUTest {

    @Test
    public void testEquals() {
        // 1. Equality with itself
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        assertTrue("A set must be equal to itself", set.equals(set));

        // 2. Equality with another Set containing the same elements (case‑insensitive)
        CaseInsensitiveSet<String> other = new CaseInsensitiveSet<>();
        other.add("apple");   // different case
        other.add("BANANA");  // different case
        assertTrue("Sets with same elements ignoring case must be equal", set.equals(other));
        assertTrue("Symmetry: other set must also consider the first equal", other.equals(set));

        // 3. Inequality when the other Set has a different size
        CaseInsensitiveSet<String> larger = new CaseInsensitiveSet<>();
        larger.addAll(set);
        larger.add("Cherry");
        assertFalse("Sets of different sizes must not be equal", set.equals(larger));

        // 4. Inequality when the other object is not a Set
        String notASet = "not a set";
        assertFalse("A Set must not be equal to an object of a different type", set.equals(notASet));

        // 5. Inequality when the other Set has same size but different elements
        CaseInsensitiveSet<String> different = new CaseInsensitiveSet<>();
        different.add("apple");
        different.add("orange"); // different element
        assertFalse("Sets with same size but different elements must not be equal", set.equals(different));
    }
}
