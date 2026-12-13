package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeepDeclaredFields_5_SBDTest {

    // Base class with various kinds of fields
    static class Base {
        private int baseField;               // should be returned
        static int staticBase;               // should NOT be returned
        transient String transientBase;     // should NOT be returned
        protected double protectedBase;      // should be returned
    }

    // Derived class that extends Base and adds its own fields
    static class Derived extends Base {
        private String derivedField;          // should be returned
        static final int staticDerived = 5;   // should NOT be returned
        transient long transientDerived;     // should NOT be returned
    }

    @Test
    public void testGetDeepDeclaredFields() {
        // First call – compute the collection
        Collection<Field> firstCall = ReflectionUtils.getDeepDeclaredFields(Derived.class);
        assertNotNull(firstCall);
        // Expect exactly three fields: baseField, protectedBase, derivedField
        assertThat(firstCall, hasSize(3));
        assertThat(firstCall, containsInAnyOrder(
                hasProperty("name", is("baseField")),
                hasProperty("name", is("protectedBase")),
                hasProperty("name", is("derivedField"))
        ));

        // Second call – should hit the cache and return the same collection instance
        Collection<Field> secondCall = ReflectionUtils.getDeepDeclaredFields(Derived.class);
        assertSame("Result should be cached and identical on subsequent calls", firstCall, secondCall);
    }
}
