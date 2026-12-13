package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeclaredFields_11_SBDTest {

    // Sample class with various kinds of fields
    private static class Sample {
        public int x;               // instance field – should be included
        private String y;           // instance field – should be included
        static long z;               // static field – should be excluded
    }

    // Simple enum to verify that internal enum fields are filtered out
    private enum MyEnum {
        ONE, TWO;
        // No user‑defined instance fields
    }

    @Test
    public void testGetDeclaredFields() {
        // ----- Normal class -------------------------------------------------
        List<Field> firstCall = ReflectionUtils.getDeclaredFields(Sample.class);
        assertNotNull("Result should not be null", firstCall);
        assertEquals("Only the two instance fields should be returned", 2, firstCall.size());

        // Verify that the correct fields are present (order is not guaranteed)
        assertThat(firstCall, Matchers.containsInAnyOrder(
                Matchers.<Field>hasProperty("name", Matchers.is("x")),
                Matchers.<Field>hasProperty("name", Matchers.is("y"))
        ));

        // ----- Caching behavior ---------------------------------------------
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(Sample.class);
        assertSame("Subsequent calls should return the cached list instance", firstCall, secondCall);

        // ----- Enum class ---------------------------------------------------
        List<Field> enumFields = ReflectionUtils.getDeclaredFields(MyEnum.class);
        assertNotNull("Enum result should not be null", enumFields);
        assertTrue("Enum class should have no fields after default filtering", enumFields.isEmpty());

        // ----- Null argument -------------------------------------------------
        try {
            ReflectionUtils.getDeclaredFields(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
