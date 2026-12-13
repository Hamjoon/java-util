package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#getClassHierarchyInfo(Class)}.
 */
public class ClassUtilities_getClassHierarchyInfo_23_SDTest {

    // -------------------------------------------------------------------------
    // Test hierarchy used for the assertions
    // -------------------------------------------------------------------------
    interface I0 {}
    interface I1 extends I0 {}
    interface I2 {}

    static class Base implements I1 {}
    static class Derived extends Base implements I2 {}

    // -------------------------------------------------------------------------
    // The single test method required
    // -------------------------------------------------------------------------
    @Test
    public void testGetClassHierarchyInfo() throws Exception {
        // Obtain the hierarchy information for the concrete class
        ClassUtilities.ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(Derived.class);

        // Verify that the distance for each type matches the expected inheritance distance
        // (distance 0 = the class itself, distance 1 = direct superclass or directly‑implemented interface, etc.)
        assertEquals("Derived should have distance 0", 0, info.getDistance(Derived.class));
        assertEquals("Base should have distance 1", 1, info.getDistance(Base.class));
        assertEquals("I2 should have distance 1 (directly implemented)", 1, info.getDistance(I2.class));
        assertEquals("I1 should have distance 2 (via Base)", 2, info.getDistance(I1.class));
        assertEquals("I0 should have distance 3 (I1 → I0)", 3, info.getDistance(I0.class));
        assertEquals("Object should have distance 2 (Derived → Base → Object)", 2, info.getDistance(Object.class));

        // -----------------------------------------------------------------
        // Verify the internal map that holds the distances.
        // The original API exposed a getAll() method, but newer versions expose
        // the map only via a private field named "distances".  We obtain it
        // reflectively so the test works with both API versions.
        // -----------------------------------------------------------------
        Field distancesField = info.getClass().getDeclaredField("distances");
        distancesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Integer> all = (Map<Class<?>, Integer>) distancesField.get(info);

        // Verify that the map contains exactly the expected keys
        assertThat("All expected types must be present",
                all.keySet(),
                Matchers.hasItems(
                        Derived.class,
                        Base.class,
                        I2.class,
                        I1.class,
                        I0.class,
                        Object.class));

        // No unexpected types should be present – the size should be exactly the number of distinct types above
        assertEquals("Unexpected number of entries in hierarchy map", 6, all.size());
    }
}
