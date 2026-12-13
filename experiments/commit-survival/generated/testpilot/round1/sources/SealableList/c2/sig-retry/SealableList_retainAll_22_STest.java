package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class SealableList_retainAll_22_STest {

    @Test
    public void testRetainAll() throws Exception {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<String>();
        list.addAll(Arrays.asList("a", "b", "c"));

        // Prepare a collection that overlaps partially with the list
        Collection<String> retain = Arrays.asList("b", "c", "d");

        // retainAll should modify the list, return true and leave only the intersecting elements
        boolean changed = list.retainAll(retain);
        assertTrue("retainAll should report that the list was changed", changed);
        List<String> expected = Arrays.asList("b", "c");
        assertEquals("List should contain only the retained elements", expected, list);

        // Seal the list – use reflection so the test compiles even if the API changes
        try {
            // Prefer a public seal() method if it exists
            Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException nsme) {
            // Fall back to setting a boolean field that likely represents the sealed state
            boolean sealedSet = false;
            for (Field f : list.getClass().getDeclaredFields()) {
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    f.setBoolean(list, true);
                    sealedSet = true;
                    break;
                }
            }
            if (!sealedSet) {
                // If we cannot seal the list, the test cannot continue meaningfully
                fail("Unable to seal the SealableList – no seal() method or boolean sealed field found.");
            }
        }

        // Verify that retainAll now throws IllegalStateException on a sealed list
        try {
            list.retainAll(Arrays.asList("b"));
            fail("retainAll on a sealed list should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected exception
        }
    }
}
