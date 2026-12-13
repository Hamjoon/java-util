package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableMap#toString()} implementation.
 */
public class SealableMap_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableMap and populate it with a few entries.
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify that the string representation contains each entry in the expected format.
        String representation = map.toString();
        assertThat("String representation should contain the entry alpha=1",
                representation, Matchers.containsString("alpha=1"));
        assertThat("String representation should contain the entry beta=2",
                representation, Matchers.containsString("beta=2"));
        assertThat("String representation should contain the entry gamma=3",
                representation, Matchers.containsString("gamma=3"));

        // The map can be sealed (if the implementation provides a seal method), but the
        // toString result must remain unchanged.  Since the seal() method may not be
        // present in all versions of SealableMap, we simply verify that the string
        // representation stays the same after any potential sealing operation.
        // If a seal method exists, it will be invoked via reflection to keep the test
        // compatible with multiple library versions.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // No seal method – nothing to do.
        } catch (Exception e) {
            fail("Unexpected exception when invoking seal(): " + e);
        }

        String sealedRepresentation = map.toString();
        assertEquals("Sealing the map should not change its string representation",
                representation, sealedRepresentation);
    }
}
