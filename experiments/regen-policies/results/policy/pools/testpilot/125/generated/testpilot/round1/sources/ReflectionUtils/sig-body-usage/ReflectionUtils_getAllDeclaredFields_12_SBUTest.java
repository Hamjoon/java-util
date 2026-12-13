package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import java.util.Set;
import java.util.HashSet;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getAllDeclaredFields_12_SBUTest {

    // Superclass with both instance and static fields
    static class SuperClass {
        private int superInstance;
        public static String superStatic;
    }

    // Subclass that inherits from SuperClass and also defines its own fields
    static class SubClass extends SuperClass {
        protected double subInstance;
        private static final long subStaticFinal = 0L;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Filter that excludes static fields
        Predicate<Field> nonStaticFilter = f -> !Modifier.isStatic(f.getModifiers());

        // Invoke the method under test
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStaticFilter);

        // Verify that the list is unmodifiable
        try {
            fields.add(null);
            fail("Returned list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Collect field names for easier assertion
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }

        // Expected instance fields from both SuperClass and SubClass
        assertEquals("Should contain exactly two non‑static fields", 2, fieldNames.size());
        assertThat(fieldNames, containsInAnyOrder("superInstance", "subInstance"));
    }
}
