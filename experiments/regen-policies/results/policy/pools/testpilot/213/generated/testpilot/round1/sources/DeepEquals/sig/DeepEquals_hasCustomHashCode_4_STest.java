package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomHashCode_4_STest {

    // Class without its own hashCode implementation (inherits from Object)
    static class NoOverride {
        // No hashCode method
    }

    // Class that provides a custom hashCode implementation
    static class WithOverride {
        @Override
        public int hashCode() {
            return 42;
        }
    }

    @Test
    public void testHasCustomHashCode() {
        // Classes that do NOT override hashCode should return false
        assertFalse("Object should not have a custom hashCode", DeepEquals.hasCustomHashCode(Object.class));
        assertFalse("Primitive wrapper (Integer) should not have a custom hashCode", DeepEquals.hasCustomHashCode(Integer.class));
        assertFalse("Custom class without hashCode override should return false", DeepEquals.hasCustomHashCode(NoOverride.class));
        assertFalse("int primitive type should return false", DeepEquals.hasCustomHashCode(int.class));

        // Classes that DO override hashCode should return true
        assertTrue("String overrides hashCode, should return true", DeepEquals.hasCustomHashCode(String.class));
        assertTrue("ArrayList overrides hashCode, should return true", DeepEquals.hasCustomHashCode(java.util.ArrayList.class));
        assertTrue("Custom class with hashCode override should return true", DeepEquals.hasCustomHashCode(WithOverride.class));
    }
}
