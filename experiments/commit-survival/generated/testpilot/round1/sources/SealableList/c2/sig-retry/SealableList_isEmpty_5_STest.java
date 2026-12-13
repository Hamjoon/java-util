package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SealableList_isEmpty_5_STest {

    /**
     * Attempts to invoke a {@code seal()} method on the supplied object via reflection.
     * If the method does not exist, the call is silently ignored – this allows the test
     * to compile against versions of {@code SealableList} that may not expose a public
     * {@code seal()} method.
     *
     * @param list the list instance to seal
     */
    private void sealIfPossible(Object list) {
        try {
            Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException ignored) {
            // The implementation does not provide a public seal() method – that's fine for this test.
        } catch (Exception e) {
            // Any other reflection problem should be surfaced as a test failure.
            fail("Failed to invoke seal() via reflection: " + e);
        }
    }

    @Test
    public void testIsEmpty() {
        // Create a new SealableList – it should be empty initially.
        SealableList<String> list = new SealableList<String>();
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty.
        list.add("first element");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Seal the list (makes it immutable) and verify that isEmpty() still reflects the content.
        sealIfPossible(list);
        assertFalse("Sealed list should still report not empty when it contains elements", list.isEmpty());

        // For completeness, create a new empty sealed list to confirm isEmpty() works on a sealed empty list.
        SealableList<String> emptySealed = new SealableList<String>();
        sealIfPossible(emptySealed);
        assertTrue("Sealed empty list must report as empty", emptySealed.isEmpty());
    }
}
