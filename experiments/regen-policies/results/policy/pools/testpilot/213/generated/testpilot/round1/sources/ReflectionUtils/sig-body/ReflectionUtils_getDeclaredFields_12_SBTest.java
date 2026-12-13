package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_12_SBTest {

    // A parent class with a field that should NOT be returned by getDeclaredFields
    private static class Parent {
        private int parentField;
    }

    // The class under test – declares three fields of various visibility and a static field
    private static class Sample extends Parent {
        public int    publicField;
        private String privateField;
        protected static double staticField;
    }

    @Test
    public void testGetDeclaredFields() throws NoSuchFieldException {
        // Act
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class);

        // Expected fields (declared directly in Sample)
        Field expectedPublic   = Sample.class.getDeclaredField("publicField");
        Field expectedPrivate  = Sample.class.getDeclaredField("privateField");
        Field expectedStatic   = Sample.class.getDeclaredField("staticField");

        // Assert size
        assertEquals("Should return exactly three declared fields", 3, fields.size());

        // Assert that the list contains exactly the expected fields, order not important
        assertThat(fields, containsInAnyOrder(expectedPublic, expectedPrivate, expectedStatic));

        // Ensure that inherited fields are NOT present
        Field inherited = Parent.class.getDeclaredField("parentField");
        assertThat("Inherited field must not be present", fields, not(hasItem(inherited)));
    }
}
