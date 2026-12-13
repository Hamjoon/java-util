package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableSet#contains(Object)} method.
 */
public class SealableSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<String>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Positive cases – elements that were added must be reported as present
        assertThat(set.contains("alpha"), is(true));
        assertThat(set.contains("beta"), is(true));
        assertThat(set.contains("gamma"), is(true));

        // Negative cases – elements that were not added must be reported as absent
        assertThat(set.contains("delta"), is(false));
        assertThat(set.contains(""), is(false));
        assertThat(set.contains(null), is(false));

        // If the SealableSet supports sealing, attempt to seal via reflection.
        // This avoids a compile‑time dependency on a possibly absent seal() method.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
            // After sealing, contains should still work correctly
            assertThat(set.contains("alpha"), is(true));
            assertThat(set.contains("delta"), is(false));
        } catch (NoSuchMethodException ignored) {
            // The seal() method does not exist in this version of SealableSet.
            // The test still validates the unsealed behavior.
        } catch (Exception e) {
            fail("Unexpected exception when invoking seal(): " + e);
        }
    }
}
