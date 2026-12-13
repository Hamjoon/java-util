package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, java.util.function.Predicate)}.
 * The test covers:
 * <ul>
 *   <li>Null‑argument validation.</li>
 *   <li>Correct filtering of fields.</li>
 *   <li>Accessibility handling for non‑public fields.</li>
 *   <li>Cache reuse – the same request returns the same (unmodifiable) list instance.</li>
 * </ul>
 */
public class ReflectionUtils_getDeclaredFields_10_SBTest {

    // Sample class with a mixture of field modifiers.
    private static class Sample {
        public int    publicField;
        private String privateField;
        protected double protectedField;
        static long staticField;
    }

    @Test
    public void testGetDeclaredFields() {
        // --------------------------------------------------------------------
        // 1. Null‑argument validation
        // --------------------------------------------------------------------
        try {
            ReflectionUtils.getDeclaredFields(null, f -> true);
            fail("Expected an exception when class argument is null");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific (NPE or IllegalArgumentException)
            assertThat(e, anyOf(instanceOf(NullPointerException.class), instanceOf(IllegalArgumentException.class)));
        }

        try {
            // Cast null to Predicate<Field> to avoid overload ambiguity
            ReflectionUtils.getDeclaredFields(Sample.class, (Predicate<Field>) null);
            fail("Expected an exception when predicate argument is null");
        } catch (Exception e) {
            assertThat(e, anyOf(instanceOf(NullPointerException.class), instanceOf(IllegalArgumentException.class)));
        }

        // --------------------------------------------------------------------
        // 2. Retrieve only non‑static fields
        // --------------------------------------------------------------------
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        List<Field> firstCall = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertNotNull(firstCall);
        // Sample has 3 non‑static fields
        assertThat(firstCall, hasSize(3));

        // Verify that each expected field is present
        assertThat(firstCall, containsInAnyOrder(
                hasProperty("name", is("publicField")),
                hasProperty("name", is("privateField")),
                hasProperty("name", is("protectedField"))
        ));

        // --------------------------------------------------------------------
        // 3. Accessibility – private field should be made accessible
        // --------------------------------------------------------------------
        Field privateField = firstCall.stream()
                .filter(f -> f.getName().equals("privateField"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("privateField not found"));
        // In modern JDKs isAccessible() is deprecated but still reflects the flag set by setAccessible(true)
        assertTrue("privateField should be accessible", privateField.isAccessible());

        // --------------------------------------------------------------------
        // 4. Cache reuse – subsequent call returns the same unmodifiable list instance
        // --------------------------------------------------------------------
        List<Field> secondCall = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertSame("Subsequent call should return cached list instance", firstCall, secondCall);
    }
}
