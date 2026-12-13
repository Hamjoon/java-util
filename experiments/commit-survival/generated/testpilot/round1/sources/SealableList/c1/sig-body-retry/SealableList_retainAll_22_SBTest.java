package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link SealableList#retainAll(Collection)}.
 *
 * The original test failed to compile because:
 *   1. The generic constructor could not be inferred – it now uses an explicit type argument.
 *   2. The {@code seal()} method is not public in the current stub – it is invoked via reflection.
 *
 * The test verifies both the normal (un‑sealed) behavior of {@code retainAll}
 * and the expected exception when the list is sealed.
 */
public class SealableList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() throws Exception {
        // ----- Unsealed behavior -------------------------------------------------
        SealableList<String> list = new SealableList<String>();
        list.addAll(Arrays.asList("alpha", "beta", "gamma", "delta"));

        // retain only "beta" and "delta"
        Collection<String> toRetain = Arrays.asList("beta", "delta", "epsilon");
        boolean changed = list.retainAll(toRetain);

        // retainAll should report that the list changed
        assertTrue("retainAll should return true when the list is modified", changed);
        // the resulting list must contain exactly the retained elements, in original order
        assertEquals("List content after retainAll is incorrect",
                Arrays.asList("beta", "delta"), new ArrayList<>(list));

        // calling retainAll with a collection that does not change the list should return false
        boolean notChanged = list.retainAll(toRetain);
        assertFalse("retainAll should return false when the list is not modified", notChanged);

        // ----- Sealed behavior ----------------------------------------------------
        // Seal the list – the concrete SealableList class may have a non‑public seal()
        // method. We invoke it via reflection to avoid compile‑time visibility issues.
        Method sealMethod = list.getClass().getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(list);

        // After sealing, any attempt to modify the list must throw an exception.
        try {
            list.retainAll(Collections.singleton("beta"));
            fail("Expected an IllegalStateException (or subclass) when calling retainAll on a sealed list");
        } catch (RuntimeException ex) {
            // The exact exception type is not documented in the stub; we accept any RuntimeException.
            // Verify that the exception is indeed caused by the sealed state.
            String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
            assertTrue("Exception message should indicate a sealed list",
                    msg.contains("sealed"));
        }
    }
}
