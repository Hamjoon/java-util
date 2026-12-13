package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_13_SUTest {

    // Simple inheritance hierarchy for testing
    static class BaseClass {
        private int baseField;
        protected String protectedField;
        public static final double STATIC_FIELD = 1.0;
    }

    static class DerivedClass extends BaseClass {
        private long derivedField;
        public int publicField;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Act: retrieve all declared fields from the derived class (including inherited)
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(DerivedClass.class);

        // Convert the list of Field objects to a set of their names for easy comparison
        Set<String> fieldNames = allFields.stream()
                                          .map(Field::getName)
                                          .collect(Collectors.toSet());

        // Expected field names from both DerivedClass and BaseClass (static fields are NOT included
        // because ReflectionUtils.getAllDeclaredFields filters out static fields)
        Set<String> expectedNames = new HashSet<>(Arrays.asList(
                "baseField",          // from BaseClass
                "protectedField",    // from BaseClass
                "derivedField",      // from DerivedClass
                "publicField"        // from DerivedClass
        ));

        // Assert that the retrieved field names match exactly the expected set
        assertEquals("ReflectionUtils.getAllDeclaredFields should return all non‑static fields from the class hierarchy",
                     expectedNames, fieldNames);
    }
}
