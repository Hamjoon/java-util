package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableSet_add_10_STest {

    @Test
    public void testAdd() throws Exception {
        // Create a new (raw) SealableSet – the implementation in this version is not generic
        @SuppressWarnings("unchecked")
        SealableSet set = new SealableSet();

        // Adding a new element should return true and the element should be present
        assertTrue("First add of 'alpha' should return true", set.add("alpha"));
        assertTrue("Set should contain 'alpha' after add", set.contains("alpha"));

        // Adding the same element again should return false and not change the set size
        int sizeAfterFirstAdd = set.size();
        assertFalse("Second add of duplicate 'alpha' should return false", set.add("alpha"));
        assertEquals("Set size should remain unchanged after duplicate add",
                sizeAfterFirstAdd, set.size());

        // Seal the set – the concrete class does not expose a public seal() method,
        // so we invoke it via reflection (the method exists in the underlying implementation).
        Method sealMethod = set.getClass().getMethod("seal");
        sealMethod.invoke(set);

        // After sealing, any attempt to modify the set must throw IllegalStateException
        try {
            set.add("beta");
            fail("Adding an element to a sealed set should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }

        // Ensure the sealed set still contains the original element and no new elements were added
        assertTrue("Sealed set should still contain the original element 'alpha'",
                set.contains("alpha"));
        assertFalse("Sealed set should not contain the element 'beta' that was not added",
                set.contains("beta"));
    }
}
