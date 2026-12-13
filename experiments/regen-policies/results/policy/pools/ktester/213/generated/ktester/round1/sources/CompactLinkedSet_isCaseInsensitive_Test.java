package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Permission;
import java.util.stream.Stream;

class CompactLinkedSet_isCaseInsensitive_Test {

    @Test
    void isCaseInsensitive_returnsTrue() {
        // given: a freshly created CompactLinkedSet instance
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        // when: we query its case‑insensitivity flag
        boolean result = set.isCaseInsensitive();
        // then: the method must return true as defined by the implementation
        assertTrue(result, "CompactLinkedSet should report case‑insensitive behavior");
    }

    @Test
    void isCaseInsensitive_remainsTrueAfterAddingElements() {
        // given: a CompactLinkedSet populated with some strings
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("Apple");
        set.add("Banana");
        // when: we query its case‑insensitivity flag again
        boolean result = set.isCaseInsensitive();
        // then: it should still be true
        assertTrue(result, "CompactLinkedSet should remain case‑insensitive after adding elements");
    }

    @Test
    void reflection_withoutSetAccessible_throwsIllegalAccessException() throws NoSuchMethodException {
        // given: a protected method obtained via reflection
        Method method = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        CompactLinkedSet<String> instance = new CompactLinkedSet<>();
        // when / then: invoking without making it accessible should raise IllegalAccessException
        assertThrows(IllegalAccessException.class, () -> method.invoke(instance));
    }

    @Test
    void reflection_withSetAccessible_returnsTrue() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        // given: the same protected method, but we make it accessible
        Method method = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        CompactLinkedSet<String> instance = new CompactLinkedSet<>();
        // when: we invoke it reflectively
        Object result = method.invoke(instance);
        // then: the returned value must be true
        assertTrue(result instanceof Boolean && (Boolean) result, "Reflectively accessed isCaseInsensitive() should return true");
    }

    @Test
    void reflection_nullTarget_throwsNullPointerException() throws NoSuchMethodException {
        // given: a protected method and a null target
        Method method = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        // when / then: invoking on null should raise NullPointerException
        assertThrows(NullPointerException.class, () -> method.invoke(null));
    }

    @Test
    void reflection_wrongArgumentCount_throwsIllegalArgumentException() throws NoSuchMethodException {
        // given: a protected method that takes no parameters
        Method method = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        CompactLinkedSet<String> instance = new CompactLinkedSet<>();
        // when / then: supplying an argument array with an extra value triggers IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> method.invoke(instance, true));
    }

    @Test
    void reflection_incompatibleClass_throwsIllegalArgumentException() throws NoSuchMethodException {
        // given: the same method but we try to invoke it on an Object instance
        Method method = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        Object incompatible = new Object();
        // when / then: IllegalArgumentException is expected because Object does not declare the method
        assertThrows(IllegalArgumentException.class, () -> method.invoke(incompatible));
    }

    @Test
    void reflection_accessDenied_throwsSecurityException() throws NoSuchMethodException {
        // Save the original SecurityManager so we can restore it after the test
        SecurityManager original = System.getSecurityManager();
        // Install a custom SecurityManager that denies reflective access checks
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Disallow the ReflectPermission that is required for setAccessible(true)
                if ("suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
                // Allow all other permissions
            }
        });
        try {
            Method method = CompactLinkedSet.class.getDeclaredMethod("isCaseInsensitive");
            // Attempt to make the method accessible – should trigger SecurityException
            assertThrows(SecurityException.class, () -> method.setAccessible(true));
        } finally {
            // Restore the original SecurityManager regardless of test outcome
            System.setSecurityManager(original);
        }
    }

    @Test
    void polymorphicCallThroughCompactSetReference_returnsTrue() {
        // given: a CompactLinkedSet instance referenced as its superclass CompactSet
        CompactSet<String> compactSetRef = new CompactLinkedSet<>();
        // when: we invoke isCaseInsensitive() through the superclass reference
        boolean result = compactSetRef.isCaseInsensitive();
        // then: the overridden implementation must still return true
        assertTrue(result, "Polymorphic call via CompactSet reference should return true");
    }
}
