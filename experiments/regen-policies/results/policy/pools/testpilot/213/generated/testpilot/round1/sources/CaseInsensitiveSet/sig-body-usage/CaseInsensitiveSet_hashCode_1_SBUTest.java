package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBUTest {

    @Test
    public void testHashCode() {
        // Create first set with mixed‑case strings
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Apple");
        set1.add("Banana");
        int hash1 = set1.hashCode();

        // Create second set with the same strings in different case
        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("apple");
        set2.add("BANANA");
        int hash2 = set2.hashCode();

        // Hash codes must be equal because the sets are case‑insensitively equal
        assertEquals("Hash codes should be equal for case‑insensitive equivalent sets", hash1, hash2);
        assertEquals("Sets should be equal", set1, set2);

        // Modify the second set – hash code must change
        set2.add("Cherry");
        int hashAfterAdd = set2.hashCode();
        assertNotEquals("Hash code should change after adding a new element", hash1, hashAfterAdd);

        // Remove an element – hash code must reflect the new content
        set2.remove("apple");
        int hashAfterRemove = set2.hashCode();
        assertNotEquals("Hash code after removal should differ from original", hash1, hashAfterRemove);

        // Verify that the hash after removal matches a freshly built set with the same elements
        CaseInsensitiveSet expected = new CaseInsensitiveSet();
        expected.add("BANANA");
        expected.add("Cherry");
        assertEquals("Hash code should match a set with identical contents", expected.hashCode(), hashAfterRemove);
    }
}
