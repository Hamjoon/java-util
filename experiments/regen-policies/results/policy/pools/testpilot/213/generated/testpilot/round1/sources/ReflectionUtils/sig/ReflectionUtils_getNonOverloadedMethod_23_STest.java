package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getNonOverloadedMethod_23_STest {

    // Helper classes for the test
    public static class SingleMethod {
        public void unique() {}
        private void hidden() {}
    }

    public static class OverloadedMethod {
        public void duplicate() {}
        public void duplicate(int x) {}
    }

    public static class InheritedOverload extends SingleMethod {
        // Overloads 'unique' from the superclass
        public void unique(String s) {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Non‑overloaded method should be found
        Method mUnique = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "unique");
        assertNotNull("Method 'unique' should be returned for a non‑overloaded case", mUnique);
        assertEquals("unique", mUnique.getName());

        // 2. Overloaded method should return null
        Method mDuplicate = ReflectionUtils.getNonOverloadedMethod(OverloadedMethod.class, "duplicate");
        assertNull("Method 'duplicate' is overloaded and should return null", mDuplicate);

        // 3. Inherited overload (method defined in superclass and overloaded in subclass) should also return null
        Method mInherited = ReflectionUtils.getNonOverloadedMethod(InheritedOverload.class, "unique");
        assertNull("Inherited overloaded method 'unique' should return null", mInherited);
    }
}
