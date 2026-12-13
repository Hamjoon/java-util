package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

public class CaseInsensitiveSet_equals_2_SBTest {

    @Test
    public void testEquals() {
        // 1. Equality with itself
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        assertTrue(set.equals(set));

        // 2. Equality with another CaseInsensitiveSet containing same elements in different case
        CaseInsensitiveSet<String> other = new CaseInsensitiveSet<>();
        other.add("apple");
        other.add("BANANA");
        assertTrue(set.equals(other));
        assertTrue(other.equals(set));

        // 3. Equality with a regular Set that has the same elements (case‑matching)
        Set<String> hash = new HashSet<>();
        hash.add("Apple");
        hash.add("Banana");
        assertTrue(set.equals(hash));

        // 4. Inequality when the other set has an extra element
        other.add("Cherry");
        assertFalse(set.equals(other));

        // 5. Inequality when the other set is missing an element
        other.remove("Cherry");
        other.remove("Apple");
        assertFalse(set.equals(other));

        // 6. Inequality when the argument is not a Set
        assertFalse(set.equals("not a set"));
        assertFalse(set.equals(null));
    }
}
