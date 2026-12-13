package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassUtilities_isPrimitive_4_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should return true
        assertThat(ClassUtilities.isPrimitive(int.class),    is(true));
        assertThat(ClassUtilities.isPrimitive(boolean.class), is(true));
        assertThat(ClassUtilities.isPrimitive(double.class),  is(true));
        assertThat(ClassUtilities.isPrimitive(void.class),    is(true));

        // Non‑primitive types – should return false
        assertThat(ClassUtilities.isPrimitive(Integer.class), is(false));
        assertThat(ClassUtilities.isPrimitive(String.class),  is(false));
        assertThat(ClassUtilities.isPrimitive(Object.class),  is(false));

        // Null argument – expected to be true according to current implementation
        assertThat(ClassUtilities.isPrimitive(null), is(true));
    }
}
