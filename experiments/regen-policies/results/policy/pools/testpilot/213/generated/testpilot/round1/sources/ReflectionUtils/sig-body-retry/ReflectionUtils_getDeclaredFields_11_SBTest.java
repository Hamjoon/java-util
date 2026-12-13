package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeclaredFields_11_SBTest {

    // Sample class with a variety of fields
    private static class Sample {
        public int publicInt;
        private String privateString;
        protected double protectedDouble;
        static long staticLong;
    }

    @Test
    public void testGetDeclaredFields() {
        // Predicate that accepts only public fields
        Predicate<Field> publicOnly = f -> Modifier.isPublic(f.getModifiers());

        // First call – should return a list containing only the public field
        List<Field> firstCall = ReflectionUtils.getDeclaredFields(Sample.class, publicOnly);
        assertNotNull("Result list must not be null", firstCall);
        assertEquals("Only one public field expected", 1, firstCall.size());

        Field publicField = firstCall.get(0);
        assertEquals("Field name must match", "publicInt", publicField.getName());
        // ReflectionUtils should have made the field accessible
        assertTrue("Field should be accessible after ReflectionUtils processing", publicField.isAccessible());

        // Second call – should return the same cached list instance
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(Sample.class, publicOnly);
        assertSame("Cached list instance should be returned on subsequent calls", firstCall, secondCall);

        // Verify that passing a null class throws an exception
        try {
            ReflectionUtils.getDeclaredFields(null, publicOnly);
            fail("Expected an exception when class argument is null");
        } catch (Exception e) {
            // The exact exception type depends on Convention.throwIfNull implementation,
            // but it must be a RuntimeException (e.g., IllegalArgumentException or NullPointerException)
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        // Verify that passing a null predicate throws an exception
        try {
            // Cast null to Predicate<Field> to disambiguate the overloaded method
            ReflectionUtils.getDeclaredFields(Sample.class, (Predicate<Field>) null);
            fail("Expected an exception when predicate argument is null");
        } catch (Exception e) {
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
