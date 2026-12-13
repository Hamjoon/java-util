package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;

public class CaseInsensitiveSet_equals_2_STest {

    @Test
    public void testEquals() {
        // Two CaseInsensitiveSet instances with same strings differing only by case
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Hello");
        set1.add("World");

        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("hello");
        set2.add("world");

        // Equality should be case‑insensitive
        assertTrue("Sets with same elements ignoring case should be equal", set1.equals(set2));
        assertTrue("Symmetric equality should hold", set2.equals(set1));

        // Different size / extra element
        CaseInsensitiveSet set3 = new CaseInsensitiveSet();
        set3.add("Hello");
        set3.add("World");
        set3.add("Extra");
        assertFalse("Sets with different sizes should not be equal", set1.equals(set3));

        // Different element content
        CaseInsensitiveSet set4 = new CaseInsensitiveSet();
        set4.add("Hello");
        set4.add("Universe");
        assertFalse("Sets with different element values should not be equal", set1.equals(set4));

        // Comparison with a standard HashSet (different type) – should be equal because
        // CaseInsensitiveSet's equals is defined in terms of element content, not class.
        HashSet<String> hashSet = new HashSet<>();
        hashSet.add("hello");
        hashSet.add("world");
        assertTrue("CaseInsensitiveSet should be equal to a Set implementation with the same elements (ignoring case)", set1.equals(hashSet));

        // Comparison with null
        assertFalse("Set should not be equal to null", set1.equals(null));

        // Reflexive property
        assertTrue("Set should be equal to itself", set1.equals(set1));
    }
}
