package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableSet_remove_11_STest {

    @Test
    public void testRemove() {
        // Create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals(3, set.size());

        // Removing an existing element should return true and actually remove it
        boolean removedAlpha = set.remove("alpha");
        assertTrue("remove should return true for existing element", removedAlpha);
        assertFalse("set should no longer contain removed element", set.contains("alpha"));
        assertEquals(2, set.size());

        // Removing a non‑existing element should return false and leave the set unchanged
        boolean removedDelta = set.remove("delta");
        assertFalse("remove should return false when element is absent", removedDelta);
        assertEquals(2, set.size());

        // Seal the set – after this, any mutating operation should fail
        set.seal();

        // Attempting to remove after sealing must throw IllegalStateException
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> set.remove("beta"));
        assertThat(thrown.getMessage(), containsString("sealed"));
        // Ensure the set still contains the element that we attempted to remove
        assertTrue(set.contains("beta"));
        assertEquals(2, set.size());
    }

    // Helper to emulate JUnit 4's assertThrows (available in JUnit 4.13+)
    private static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable executable) {
        try {
            executable.run();
        } catch (Throwable actualThrown) {
            if (expectedType.isInstance(actualThrown)) {
                @SuppressWarnings("unchecked")
                T casted = (T) actualThrown;
                return casted;
            }
            String mismatch = String.format("Expected exception of type %s but caught %s",
                    expectedType.getName(), actualThrown.getClass().getName());
            fail(mismatch);
        }
        fail("Expected exception of type " + expectedType.getName() + " but no exception was thrown");
        return null; // unreachable
    }
}
