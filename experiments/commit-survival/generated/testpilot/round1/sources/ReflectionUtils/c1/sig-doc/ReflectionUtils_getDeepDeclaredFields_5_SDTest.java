package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;
import java.util.Arrays;
import java.util.stream.Collectors;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFields_5_SDTest {

    // ----- Test fixtures ----------------------------------------------------
    static class Base {
        private int basePrivate;
        protected String baseProtected;
        public static int staticBase;
        transient long transientBase;
    }

    static class Derived extends Base {
        private double derivedPrivate;
        public int publicField;
    }

    static class Outer {
        class Inner {
            // No explicit fields – the compiler will generate a synthetic
            // this$0 field which must be filtered out by getDeepDeclaredFields.
        }
    }

    // ----- Test ------------------------------------------------------------
    @Test
    public void testGetDeepDeclaredFields() {
        // 1. Verify inheritance handling and modifier filtering
        Collection<Field> fields = ReflectionUtils.getDeepDeclaredFields(Derived.class);
        assertNotNull("Resulting collection must not be null", fields);
        assertEquals("Derived should expose exactly 4 non‑static, non‑transient fields",
                4, fields.size());

        Set<String> names = fields.stream()
                                  .map(Field::getName)
                                  .collect(Collectors.toSet());

        assertTrue("Missing expected field: basePrivate",
                names.containsAll(Arrays.asList("basePrivate", "baseProtected",
                                                "derivedPrivate", "publicField")));
        assertFalse("Static fields must be excluded", names.contains("staticBase"));
        assertFalse("Transient fields must be excluded", names.contains("transientBase"));

        // 2. Verify caching – the same collection instance should be returned on a second call
        Collection<Field> fieldsAgain = ReflectionUtils.getDeepDeclaredFields(Derived.class);
        assertSame("Subsequent calls should return the cached collection instance",
                fields, fieldsAgain);

        // 3. Verify synthetic fields (e.g., this$0) are not returned for inner classes
        Collection<Field> innerFields = ReflectionUtils.getDeepDeclaredFields(Outer.Inner.class);
        assertNotNull("Result for inner class must not be null", innerFields);
        boolean hasSynthetic = innerFields.stream()
                                          .anyMatch(f -> f.getName().startsWith("this$"));
        assertFalse("Synthetic fields (this$*) must be filtered out", hasSynthetic);
    }
}
