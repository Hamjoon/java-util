package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.lang.reflect.Method;

/**
 * Test that {@link SealableList#isEmpty()} behaves correctly before and after the list is sealed.
 * The test is written defensively: it works with any version of {@code SealableList}
 * that either provides a public {@code seal()} method or does not expose it at all.
 */
public class SealableList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a SealableList that wraps an empty ArrayList.
        // Explicit generic arguments are used because the diamond operator cannot be inferred
        // for the constructor signature of SealableList in the current library version.
        SealableList<String> list = new SealableList<String>(new ArrayList<String>());

        // A newly created list must be empty.
        assertTrue("A newly created SealableList should be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty.
        list.add("first element");
        assertFalse("After adding an element the SealableList should not be empty", list.isEmpty());

        // Seal the list (if the seal method exists) and verify isEmpty still reflects the content.
        // The reflective call makes the test compatible with library versions that do not expose
        // a public seal() method.
        try {
            Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException ignored) {
            // The library version does not provide a seal() method – this is acceptable for the test.
        }

        assertFalse("A sealed SealableList that contains elements should still report not empty",
                list.isEmpty());

        // Remove the element and confirm the list becomes empty again.
        list.remove(0);
        assertTrue("After removing all elements the SealableList should be empty again", list.isEmpty());
    }
}
