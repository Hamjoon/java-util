package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeclaredFields_11_SDTest {

    // Simple class with instance and static fields
    static class Sample {
        int a;
        static int s;
        String b;
    }

    // Subclass to verify that only declared fields are returned (no inheritance)
    static class SubSample extends Sample {
        double c;
    }

    // Enum with a user‑defined field to verify exclusion of synthetic enum fields
    enum MyEnum {
        ONE, TWO;
        private int value;
    }

    @Test
    public void testGetDeclaredFields() {
        // ----- Normal class -----
        List<Field> sampleFields = ReflectionUtils.getDeclaredFields(Sample.class);
        List<String> sampleNames = sampleFields.stream()
                                               .map(Field::getName)
                                               .collect(Collectors.toList());

        // Only instance fields should be present; static field "s" must be filtered out
        assertThat(sampleNames, Matchers.containsInAnyOrder("a", "b"));
        assertFalse("Static field should be excluded", sampleNames.contains("s"));

        // ----- Subclass (no inheritance) -----
        List<Field> subFields = ReflectionUtils.getDeclaredFields(SubSample.class);
        List<String> subNames = subFields.stream()
                                         .map(Field::getName)
                                         .collect(Collectors.toList());

        // Only the field declared in SubSample should appear
        assertThat(subNames, Matchers.containsInAnyOrder("c"));
        assertFalse("Inherited field should be excluded", subNames.contains("a"));
        assertFalse("Inherited field should be excluded", subNames.contains("b"));

        // ----- Enum (synthetic fields filtered) -----
        List<Field> enumFields = ReflectionUtils.getDeclaredFields(MyEnum.class);
        List<String> enumNames = enumFields.stream()
                                           .map(Field::getName)
                                           .collect(Collectors.toList());

        // The only user‑defined field is "value"
        assertThat(enumNames, Matchers.containsInAnyOrder("value"));
        // Ensure typical synthetic enum fields are not present
        assertFalse("Synthetic enum field should be excluded", enumNames.contains("$VALUES"));
        assertFalse("Synthetic enum field should be excluded", enumNames.contains("ENUM$VALUES"));
        assertFalse("Enum base field should be excluded", enumNames.contains("ordinal"));
        assertFalse("Enum base field should be excluded", enumNames.contains("hash"));

        // ----- Null argument handling -----
        try {
            ReflectionUtils.getDeclaredFields(null);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
