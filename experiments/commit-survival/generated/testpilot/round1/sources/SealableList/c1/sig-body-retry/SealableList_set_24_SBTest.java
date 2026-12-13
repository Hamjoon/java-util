package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fixed test for {@link SealableList}. The original test failed to compile because
 * the current version of {@code SealableList} is not generic and does not expose a
 * {@code seal()} method directly. This version works with the non‑generic class
 * and uses reflection to invoke either {@code seal()} or {@code setSealed(boolean)}
 * (whichever is available) to put the list into a sealed state.
 */
public class SealableList_set_24_SBTest {

    @Test
    public void testSet() throws Exception {
        // Prepare a mutable backing list
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        // SealableList in this code base is not generic, so we use the raw type
        SealableList sealable = new SealableList(backing);

        // Verify normal set operation works and returns the previous element
        Object previous = sealable.set(1, "delta");
        assertEquals("beta", previous);
        assertEquals("delta", sealable.get(1));
        assertEquals("delta", backing.get(1)); // underlying list is also updated

        // Seal the list – the concrete API may be `seal()` or `setSealed(boolean)`
        // Use reflection to support either version without a compile‑time dependency.
        try {
            Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (NoSuchMethodException e) {
            // Fallback to a possible alternative API
            Method setSealed = sealable.getClass().getMethod("setSealed", boolean.class);
            setSealed.invoke(sealable, true);
        }

        // After sealing, any attempt to modify via set() must throw IllegalStateException
        try {
            sealable.set(0, "epsilon");
            fail("Expected IllegalStateException when calling set on a sealed SealableList");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Ensure the list content has not changed after the failed set
        assertEquals("alpha", sealable.get(0));
        assertEquals("alpha", backing.get(0));
    }
}
