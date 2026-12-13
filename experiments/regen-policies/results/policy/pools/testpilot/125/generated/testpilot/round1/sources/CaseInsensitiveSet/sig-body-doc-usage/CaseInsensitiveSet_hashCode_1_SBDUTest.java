package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;

/**
 * Tests for {@link CaseInsensitiveSet#hashCode()}.
 */
public class CaseInsensitiveSet_hashCode_1_SBDUTest {

    @Test
    public void testHashCode() {
        // Set 1 with mixed‑case element
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("TeSt");
        int hash1 = set1.hashCode();

        // Set 2 with same element in lower case – hash codes must be equal
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("test");
        int hash2 = set2.hashCode();

        assertEquals("Hash codes must be equal for case‑insensitive equivalents", hash1, hash2);

        // Adding another case‑variant of the same element must not change the hash code
        int before = set1.hashCode();
        set1.add("TEST");
        int after = set1.hashCode();
        assertEquals("Hash code must remain unchanged when adding a duplicate case‑insensitive element", before, after);

        // The hash code should be identical to the hash code of a normal Set containing the
        // lower‑cased representation of the elements (the underlying map stores keys in lower case)
        HashSet<String> expected = new HashSet<>();
        expected.add("test"); // lower‑cased version
        assertEquals("Hash code should match that of a standard Set with lower‑cased keys",
                     expected.hashCode(),
                     set1.hashCode());
    }
}
