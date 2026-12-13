package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getDeclaredFields_6_STest {

    // Simple class hierarchy to exercise the utility method
    static class SuperClass {
        private int superField;
        protected String another;
    }

    static class SubClass extends SuperClass {
        public double subField;
    }

    @Test
    public void testGetDeclaredFields() {
        Collection<Field> fields = new ArrayList<>();

        // Invoke the method under test
        ReflectionUtils.getDeclaredFields(SubClass.class, fields);

        // Extract field names for easier assertion
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // Verify that all declared fields from the hierarchy are present
        assertThat(fieldNames, containsInAnyOrder("superField", "another", "subField"));
    }
}
