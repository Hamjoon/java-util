package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

public class CompactSet_contains_3_SBTest {

    @Test
    public void testContains() throws Exception {
        // Create a CompactSet instance (generic type is irrelevant for the test)
        CompactSet<Integer> cs = new CompactSet<>();

        // Access the private field that stores the internal representation
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);

        // -------------------------------------------------
        // 1) Internal representation is an Object[] (compact size)
        // -------------------------------------------------
        Object[] array = new Object[]{1, 2, 3};
        valField.set(cs, array);

        assertTrue("CompactSet should contain 2 when backed by Object[]", cs.contains(2));
        assertFalse("CompactSet should not contain 4 when backed by Object[]", cs.contains(4));

        // -------------------------------------------------
        // 2) Internal representation is a Set (size > compactSize)
        // -------------------------------------------------
        Set<Integer> set = new HashSet<>();
        set.add(5);
        set.add(6);
        valField.set(cs, set);

        assertTrue("CompactSet should contain 5 when backed by Set", cs.contains(5));
        assertFalse("CompactSet should not contain 1 when backed by Set", cs.contains(1));

        // -------------------------------------------------
        // 3) Empty representation (val == null)
        // -------------------------------------------------
        valField.set(cs, null);
        assertFalse("CompactSet should return false when empty (val == null)", cs.contains(1));
    }
}
