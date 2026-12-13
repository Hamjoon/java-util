package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#isPrimitive(Class)}.
 */
public class ClassUtilities_isPrimitive_4_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertThat(ClassUtilities.isPrimitive(boolean.class), Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(byte.class),    Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(char.class),    Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(short.class),   Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(int.class),     Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(long.class),    Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(float.class),   Matchers.is(true));
        assertThat(ClassUtilities.isPrimitive(double.class),  Matchers.is(true));

        // Void – not a primitive (depends on implementation, but most utilities treat it as non‑primitive)
        assertThat(ClassUtilities.isPrimitive(void.class),    Matchers.is(false));

        // Wrapper classes – should be false
        assertThat(ClassUtilities.isPrimitive(Boolean.class), Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Byte.class),    Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Character.class), Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Short.class),   Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Integer.class), Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Long.class),    Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Float.class),   Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(Double.class),  Matchers.is(false));

        // Array types – should be false
        assertThat(ClassUtilities.isPrimitive(int[].class),   Matchers.is(false));
        assertThat(ClassUtilities.isPrimitive(boolean[].class), Matchers.is(false));

        // Null argument – should safely return false (no NPE)
        assertThat(ClassUtilities.isPrimitive(null),          Matchers.is(false));
    }
}
