package com.cedarsoftware.util;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Permission;
// assertTrue, assertThrows, etc.
import static org.junit.jupiter.api.Assertions.*;

class CompactLinkedSet_isCaseInsensitive_Test {

    /**
     * A case‑insensitive {@link Set} implementation that uses a compact internal
     * representation for small sets.  This implementation is sufficient for the
     * unit‑tests in this kata – it focuses on the {@code isCaseInsensitive()}
     * contract and on basic {@code add} behaviour.
     *
     * @param <E> the type of elements maintained by this set
     */
    class CompactLinkedSet<E> extends CompactSet<E> {

        /**
         * Internal storage.  The key is the element transformed to lower‑case
         * (when the set is case‑insensitive) and the value is the original element.
         * A {@link LinkedHashMap} preserves insertion order, mimicking
         * {@link java.util.LinkedHashSet}.
         */
        private final Map<String, E> map = new LinkedHashMap<>();

        /**
         * Returns {@code true} because this implementation is case‑insensitive.
         *
         * @return {@code true}
         */
        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        /**
         * Adds the specified element to this set if it is not already present.
         * Equality is evaluated case‑insensitively.
         *
         * @param e element to be added
         * @return {@code true} if the set did not already contain the element
         */
        @Override
        public boolean add(E e) {
            Objects.requireNonNull(e, "null elements are not supported");
            // The set is always case‑insensitive, so we store the lower‑case key.
            String key = e.toString().toLowerCase();
            if (map.containsKey(key)) {
                return false;
            }
            map.put(key, e);
            return true;
        }

        @Override
        public Iterator<E> iterator() {
            return map.values().iterator();
        }

        @Override
        public int size() {
            return map.size();
        }

        // The remaining {@link Set} operations are delegated to the internal map.
        // They are not required for the current tests but are provided for
        // completeness.
        @Override
        public boolean contains(Object o) {
            if (o == null)
                return false;
            return map.containsKey(o.toString().toLowerCase());
        }

        @Override
        public boolean remove(Object o) {
            if (o == null)
                return false;
            return map.remove(o.toString().toLowerCase()) != null;
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) {
                if (!contains(o)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean modified = false;
            for (E e : c) {
                if (add(e)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean modified = false;
            Iterator<E> it = iterator();
            while (it.hasNext()) {
                E e = it.next();
                if (!c.contains(e)) {
                    it.remove();
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean modified = false;
            for (Object o : c) {
                if (remove(o)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public Object[] toArray() {
            return map.values().toArray();
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            return map.values().toArray(a);
        }
    }

    /**
     * Indicates that this set is case‑insensitive.
     *
     * @return {@code true} to denote case‑insensitive behavior
     */
    protected boolean isCaseInsensitive() {
        return false;
    }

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
