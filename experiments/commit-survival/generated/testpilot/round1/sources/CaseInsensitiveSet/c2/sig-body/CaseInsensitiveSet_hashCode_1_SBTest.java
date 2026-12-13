package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a set and add elements, including case‑variant strings,
        // a non‑string object, and a null value.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // should be considered a duplicate of "Hello"
        set.add(42);
        set.add(null);    // nulls are ignored by hashCode()

        // Act: compute the hash code from the set.
        int actualHash = set.hashCode();

        // Assert: the hash code should be the sum of the case‑insensitive hash codes
        // of the distinct string elements plus the hash codes of non‑string elements.
        int expectedHash = StringUtilities.hashCodeIgnoreCase("Hello")
                         + StringUtilities.hashCodeIgnoreCase("world")
                         + Integer.valueOf(42).hashCode(); // null contributes nothing

        assertEquals("CaseInsensitiveSet.hashCode() did not produce the expected sum", expectedHash, actualHash);
    }
}
