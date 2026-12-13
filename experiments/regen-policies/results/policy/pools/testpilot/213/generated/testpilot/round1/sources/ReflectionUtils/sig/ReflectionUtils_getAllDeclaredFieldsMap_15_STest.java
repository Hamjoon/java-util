package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFieldsMap(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFieldsMap_15_STest {

    // ----- Test hierarchy -------------------------------------------------
    static class BaseClass {
        private int a;                     // instance, private
        protected String b;                // instance, protected
        public static int c;               // static, should be filtered out
    }

    static class SubClass extends BaseClass {
        private double d;                  // instance, private
        public String e;                   // instance, public
        static final long f = 42L;         // static final, should be filtered out
    }

    @Test
    public void testGetAllDeclaredFieldsMap() {
        // Predicate that excludes static fields
        Predicate<Field> nonStatic = field -> !Modifier.isStatic(field.getModifiers());

        // Invoke the method under test
        Map<String, Field> fieldMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, nonStatic);

        // ---- Verify size and presence of expected fields -----------------
        // Expected non‑static fields: a, b, d, e
        assertEquals("Map should contain exactly 4 non‑static fields", 4, fieldMap.size());
        assertTrue("Map should contain field 'a'", fieldMap.containsKey("a"));
        assertTrue("Map should contain field 'b'", fieldMap.containsKey("b"));
        assertTrue("Map should contain field 'd'", fieldMap.containsKey("d"));
        assertTrue("Map should contain field 'e'", fieldMap.containsKey("e"));

        // ---- Verify declaring class of each field ------------------------
        assertEquals("Field 'a' should be declared in BaseClass",
                BaseClass.class, fieldMap.get("a").getDeclaringClass());
        assertEquals("Field 'b' should be declared in BaseClass",
                BaseClass.class, fieldMap.get("b").getDeclaringClass());
        assertEquals("Field 'd' should be declared in SubClass",
                SubClass.class, fieldMap.get("d").getDeclaringClass());
        assertEquals("Field 'e' should be declared in SubClass",
                SubClass.class, fieldMap.get("e").getDeclaringClass());

        // ---- Verify that static fields are indeed filtered out -------------
        assertFalse("Static field 'c' must not be present", fieldMap.containsKey("c"));
        assertFalse("Static field 'f' must not be present", fieldMap.containsKey("f"));

        // ---- Additional predicate test: only String‑typed fields ----------
        Predicate<Field> stringFields = field -> field.getType().equals(String.class);
        Map<String, Field> stringMap = ReflectionUtils.getAllDeclaredFieldsMap(SubClass.class, stringFields);
        assertThat("Only String fields should be returned",
                stringMap.keySet(), Matchers.containsInAnyOrder("b", "e"));
        assertEquals("Field 'b' should be from BaseClass", BaseClass.class, stringMap.get("b").getDeclaringClass());
        assertEquals("Field 'e' should be from SubClass", SubClass.class, stringMap.get("e").getDeclaringClass());
    }
}
