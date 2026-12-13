package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeclaredFields_12_SDTest {

    // Sample class with a mix of instance and static fields.
    private static class Sample {
        public int instancePublic;
        private String instancePrivate;
        protected static double staticProtected;
    }

    @Test
    public void testGetDeclaredFields() throws Exception {
        // 1. Verify that a null argument throws IllegalArgumentException.
        try {
            ReflectionUtils.getDeclaredFields(null);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 2. Retrieve declared fields for Sample.class.
        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class);

        // 3. The default filter should exclude static fields, leaving only the two instance fields.
        assertThat("Expected exactly two fields (instancePublic, instancePrivate)",
                fields, Matchers.hasSize(2));
        assertThat("Field names should match the instance fields",
                fields,
                Matchers.containsInAnyOrder(
                        Matchers.hasProperty("name", Matchers.is("instancePublic")),
                        Matchers.hasProperty("name", Matchers.is("instancePrivate"))
                ));

        // 4. The returned list must be unmodifiable.
        try {
            fields.add(Sample.class.getDeclaredField("staticProtected"));
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 5. Verify caching – a second call should return the same (identical) list instance.
        List<Field> fieldsSecondCall = ReflectionUtils.getDeclaredFields(Sample.class);
        assertSame("Subsequent calls should return the cached list instance", fields, fieldsSecondCall);
    }
}
