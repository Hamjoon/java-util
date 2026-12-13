package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

public class ReflectionUtils_getDeclaredFields_12_SDUTest {

    // Simple class with instance and static fields
    static class Sample {
        private int a;
        public String b;
        static double staticField;
        private static final int CONST = 5;
    }

    // Enum with an instance field and a static field (the static field should be filtered out)
    enum MyEnum {
        ONE, TWO;
        private int value;
        private static final String INTERNAL = "x";
    }

    @Test
    public void testGetDeclaredFields() {
        // ----- Normal class -----
        List<Field> sampleFields = ReflectionUtils.getDeclaredFields(Sample.class);
        assertNotNull(sampleFields);
        // only the two instance fields should be present
        assertEquals(2, sampleFields.size());
        assertTrue(sampleFields.stream().anyMatch(f -> f.getName().equals("a")));
        assertTrue(sampleFields.stream().anyMatch(f -> f.getName().equals("b")));
        // ensure no static fields are returned
        for (Field f : sampleFields) {
            assertFalse("Static field should be filtered out: " + f.getName(),
                    Modifier.isStatic(f.getModifiers()));
        }

        // ----- Enum class -----
        List<Field> enumFields = ReflectionUtils.getDeclaredFields(MyEnum.class);
        assertNotNull(enumFields);
        // the only field that should survive the default filter is the instance field 'value'
        assertEquals(1, enumFields.size());
        assertEquals("value", enumFields.get(0).getName());

        // ----- Null argument -----
        try {
            ReflectionUtils.getDeclaredFields(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ----- Caching behavior (same list instance on repeated calls) -----
        List<Field> sampleFieldsAgain = ReflectionUtils.getDeclaredFields(Sample.class);
        assertSame("Result should be cached and return the same list instance",
                sampleFields, sampleFieldsAgain);
    }
}
