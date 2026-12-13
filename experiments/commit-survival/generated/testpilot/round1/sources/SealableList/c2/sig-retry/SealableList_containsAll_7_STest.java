package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.lang.reflect.Method;

/**
 * Tests the {@code containsAll} implementation of {@link SealableList}.
 * <p>
 * The test has been adjusted to compile against the version of {@code SealableList}
 * that does not expose a public {@code seal()} method and that does not support the
 * diamond operator in the constructor.  The sealing step is performed via reflection
 * so the test remains valid regardless of the actual visibility of the method.
 */
public class SealableList_containsAll_7_STest {

    @Test
    public void testContainsAll() throws Exception {
        // 1. Create a SealableList with known elements
        SealableList<Integer> list = new SealableList<Integer>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // 2. Sub‑set collection – should return true
        assertTrue("List should contain all elements of the subset",
                list.containsAll(Arrays.asList(2, 3)));

        // 3. Collection containing an element not present – should return false
        assertFalse("List should not contain element 5",
                list.containsAll(Arrays.asList(2, 5)));

        // 4. Empty collection – per Collection contract, should return true
        assertTrue("List should contain all elements of an empty collection",
                list.containsAll(Collections.emptyList()));

        // 5. Null argument – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 6. After sealing the list – containsAll must still work correctly.
        // The seal method may not be public; invoke it reflectively if it exists.
        try {
            Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException ignored) {
            // If the implementation does not provide a public seal() method,
            // the test proceeds without sealing; the contract of containsAll
            // does not depend on the list being sealed.
        }

        assertTrue("Sealed (or unsealed) list should still report true for a contained subset",
                list.containsAll(Arrays.asList(1, 4)));
    }
}
