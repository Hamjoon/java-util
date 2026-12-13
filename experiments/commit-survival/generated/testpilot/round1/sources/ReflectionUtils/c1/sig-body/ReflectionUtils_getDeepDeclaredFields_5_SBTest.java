package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeepDeclaredFields_5_SBTest {

    // Simple inheritance hierarchy for testing
    static class SuperClass {
        private int superPrivate;
        protected String superProtected;
    }

    static class SubClass extends SuperClass {
        public double subPublic;
    }

    @Test
    public void testGetDeepDeclaredFields() {
        // First call – should collect fields from both SubClass and SuperClass
        Collection<Field> firstCall = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        assertNotNull(firstCall);
        assertThat(firstCall, hasSize(3));

        // Verify that all expected field names are present (order is not guaranteed)
        assertThat(firstCall, containsInAnyOrder(
                hasProperty("name", is("superPrivate")),
                hasProperty("name", is("superProtected")),
                hasProperty("name", is("subPublic"))
        ));

        // Second call – should return the cached collection (same instance)
        Collection<Field> secondCall = ReflectionUtils.getDeepDeclaredFields(SubClass.class);
        assertSame("The cached collection should be returned on subsequent calls", firstCall, secondCall);
    }
}
