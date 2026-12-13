package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFields_5_SBTest {

    // ----- Test hierarchy -------------------------------------------------
    static class BaseClass {
        private int basePrivate;
        protected String baseProtected;
    }

    static class SubClass extends BaseClass {
        public double subPublic;
    }
    // ---------------------------------------------------------------------

    @Test
    public void testGetDeepDeclaredFields() {
        // First invocation – should collect fields from the whole hierarchy
        Collection<Field> first = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        assertNotNull("Resulting collection must not be null", first);

        Set<String> fieldNames = first.stream()
                                      .map(Field::getName)
                                      .collect(Collectors.toSet());

        // Expect exactly the three declared fields
        assertEquals("Unexpected number of deep declared fields", 3, fieldNames.size());
        assertTrue("Missing field from BaseClass (private)", fieldNames.contains("basePrivate"));
        assertTrue("Missing field from BaseClass (protected)", fieldNames.contains("baseProtected"));
        assertTrue("Missing field from SubClass (public)", fieldNames.contains("subPublic"));

        // Second invocation – should return the cached collection instance
        Collection<Field> second = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        assertSame("Subsequent call should return the cached collection instance", first, second);
    }
}
