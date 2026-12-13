package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getField(Class, String)}.
 */
public class ReflectionUtils_getField_10_SBUTest {

    // Simple class hierarchy to exercise inherited fields
    static class SuperClass {
        private int superField;
    }

    static class SubClass extends SuperClass {
        public String subField;
    }

    @Test
    public void testGetField() {
        // 1. Directly declared field in the subclass
        Field sub = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("Field 'subField' should be found", sub);
        assertEquals("subField", sub.getName());
        assertEquals(SubClass.class, sub.getDeclaringClass());

        // 2. Inherited field from the superclass
        Field sup = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("Inherited field 'superField' should be found", sup);
        assertEquals("superField", sup.getName());
        assertEquals(SuperClass.class, sup.getDeclaringClass());

        // 3. Non‑existent field returns null
        Field missing = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Non‑existent field should return null", missing);

        // 4. Null class argument – should throw (implementation uses Convention.throwIfNull)
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected an exception when class argument is null");
        } catch (Exception e) {
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NullPointerException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)));
        }

        // 5. Null field name argument – should also throw
        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected an exception when fieldName argument is null");
        } catch (Exception e) {
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NullPointerException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }
}
