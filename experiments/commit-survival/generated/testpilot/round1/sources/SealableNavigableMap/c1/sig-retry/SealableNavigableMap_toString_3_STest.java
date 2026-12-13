package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableNavigableMap#toString()} implementation.
 * The map should present its entries in the natural (sorted) order of the keys,
 * and the string representation must remain valid after the map is sealed (if sealing is supported).
 */
public class SealableNavigableMap_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a map and insert entries out of order
        // SealableNavigableMap is not generic in this version, so we use the raw type.
        SealableNavigableMap map = new SealableNavigableMap();
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);

        // Act: obtain the string representation before sealing
        String beforeSeal = map.toString();

        // Assert: the representation must contain all entries in sorted key order
        assertThat(beforeSeal, Matchers.startsWith("{"));
        assertThat(beforeSeal, Matchers.endsWith("}"));
        assertThat(beforeSeal, Matchers.containsString("a=1"));
        assertThat(beforeSeal, Matchers.containsString("b=2"));
        assertThat(beforeSeal, Matchers.containsString("c=3"));

        // Verify ordering of the substrings (a before b before c)
        int idxA = beforeSeal.indexOf("a=1");
        int idxB = beforeSeal.indexOf("b=2");
        int idxC = beforeSeal.indexOf("c=3");
        assertTrue("Key 'a' should appear before 'b'", idxA >= 0 && idxA < idxB);
        assertTrue("Key 'b' should appear before 'c'", idxB >= 0 && idxB < idxC);

        // Act: attempt to seal the map (using reflection so the test compiles even if the method is absent)
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // The SealableNavigableMap implementation does not provide a seal() method.
            // In this case we simply skip sealing; the toString contract should still hold.
        }

        // Obtain the string representation again
        String afterSeal = map.toString();

        // Assert: sealing (if performed) must not change the string representation
        assertEquals("String representation must be unchanged after sealing", beforeSeal, afterSeal);
    }
}
