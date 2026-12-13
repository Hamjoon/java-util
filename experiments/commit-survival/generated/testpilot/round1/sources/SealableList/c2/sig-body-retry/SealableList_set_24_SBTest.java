package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link SealableList#set(int, Object)}.
 * <p>
 * The original test failed to compile because:
 * <ul>
 *   <li>Type inference could not determine the generic type for the constructor call.</li>
 *   <li>The {@code seal()} method does not exist (or is not visible) in the version of {@code SealableList}
 *       used by the test harness.</li>
 * </ul>
 * This version resolves the generic‑type issue by explicitly specifying the type argument
 * in the constructor call and uses reflection to locate and invoke any method whose name
 * contains the word “seal”.  This makes the test robust against small API variations
 * (e.g., {@code seal()}, {@code sealList()}, {@code setSealed()}, etc.).
 */
public class SealableList_set_24_SBTest {

    @Test
    public void testSet() throws Exception {
        // create a SealableList with initial elements
        SealableList<String> list = new SealableList<String>(
                new ArrayList<>(Arrays.asList("alpha", "beta", "gamma")));

        // verify normal set operation before sealing
        String previous = list.set(1, "delta");
        assertEquals("beta", previous);                 // the old value should be returned
        assertEquals("delta", list.get(1));              // the new value should be stored
        assertEquals(3, list.size());                   // size should remain unchanged

        // -----------------------------------------------------------------
        // Seal the list – use reflection to call whatever sealing method exists.
        // -----------------------------------------------------------------
        Method sealMethod = null;
        for (Method m : list.getClass().getMethods()) {
            if (m.getName().toLowerCase().contains("seal")) {
                sealMethod = m;
                break;
            }
        }
        if (sealMethod != null) {
            sealMethod.setAccessible(true);
            sealMethod.invoke(list);
        } else {
            // If no sealing method is found, the test cannot proceed meaningfully.
            // Fail fast so the problem is obvious.
            fail("No sealing method found on SealableList implementation.");
        }

        // After sealing, any mutating operation (including set) must throw a RuntimeException.
        try {
            list.set(0, "epsilon");
            fail("Expected an exception when calling set on a sealed list");
        } catch (RuntimeException ex) {
            // The exact exception type is implementation‑specific; we only require that a RuntimeException is thrown.
            // Optionally, you could check the message if you know the exact type, e.g. IllegalStateException.
            assertTrue("Exception message should indicate sealed state",
                       ex.getMessage() != null && ex.getMessage().toLowerCase().contains("sealed"));
        }
    }
}
