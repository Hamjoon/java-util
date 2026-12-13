package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFieldsMap_16_SDTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    static class BaseClass {
        public int basePublic;
        protected String baseProtected;
        private double basePrivate;
        static long baseStatic;               // should be filtered out
    }

    static class SubClass extends BaseClass {
        public int subPublic;
        // field with same name as in BaseClass – forces a name‑collision handling
        private int basePublic;
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // 1️⃣  Normal usage – retrieve the map for SubClass
        Map<String, Field> map = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class);
        assertNotNull("Resulting map must not be null", map);

        // 2️⃣  Verify that static fields are filtered out
        assertFalse("Static fields must be excluded", map.containsKey("baseStatic"));

        // 3️⃣  Verify that all instance fields (including inherited) are present
        assertTrue("Inherited public field must be present", map.containsKey("basePublic"));
        assertTrue("Inherited protected field must be present", map.containsKey("baseProtected"));
        assertTrue("Inherited private field must be present", map.containsKey("basePrivate"));
        assertTrue("Subclass public field must be present", map.containsKey("subPublic"));

        // 4️⃣  Verify collision handling – there are two fields named 'basePublic'
        //     The utility should expose at least one qualified key (e.g. "SubClass.basePublic")
        boolean hasQualifiedCollision = map.keySet().stream()
                .anyMatch(k -> k.endsWith(".basePublic"));
        assertTrue("A qualified key for the colliding field must exist", hasQualifiedCollision);

        // 5️⃣  Verify the total number of entries (5 instance fields, static excluded)
        assertEquals("Map should contain exactly 5 entries", 5, map.size());

        // 6️⃣  Verify that passing a null class throws IllegalArgumentException
        try {
            ReflectionUtils.getAllDeclaredFieldsMap(null);
            fail("Calling getAllDeclaredFieldsMap(null) must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
