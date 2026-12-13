package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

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
    public void testGetClassHierarchyInfo() {
        // Obtain the hierarchy information for the concrete class
        ClassUtilities.ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(Derived.class);

        // Verify that the distance for each type matches the expected inheritance distance
        // (distance 0 = the class itself, distance 1 = direct superclass or directly‑implemented interface, etc.)
        assertEquals("Derived should have distance 0", 0, info.getDistance(Derived.class).intValue());
        assertEquals("Base should have distance 1", 1, info.getDistance(Base.class).intValue());
        assertEquals("I2 should have distance 1 (directly implemented)", 1, info.getDistance(I2.class).intValue());
        assertEquals("I1 should have distance 2 (via Base)", 2, info.getDistance(I1.class).intValue());
        assertEquals("I0 should have distance 3 (I1 → I0)", 3, info.getDistance(I0.class).intValue());
        assertEquals("Object should have distance 2 (Derived → Base → Object)", 2, info.getDistance(Object.class).intValue());

        // Verify that the map returned by getAll() contains exactly the expected keys
        Map<Class<?>, Integer> all = info.getAll();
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
