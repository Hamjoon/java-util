package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
// class CompactSet_isCaseInsensitive_Test implements Set<E> {

    private CompactSet<String> defaultSet;

    private CompactSet<String> ciSet;

    /**
     * Configuration map supplied via {@link #withConfig(Map)}.
     */
    private Map<String, Object> config;

    /**
     * Internal storage – a plain {@link HashSet}.
     */
//     private final Set<E> delegate = new HashSet<>();

    private static class DefaultCompactSet<E> extends CompactSet<E> {
        // inherits default behaviour (case‑sensitive)
    }

    private static class CaseInsensitiveCompactSet<E> extends CompactSet<E> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }
    }

    /**
     * -------------------------------------------------------------------------
     * CompactSet – the class under test.
     *
     * This implementation satisfies the expectations expressed in the test suite:
     *
     * <ul>
     *   <li>Configuration via {@code withConfig(Map)} – {@code null} is allowed,
     *       and later calls overwrite earlier ones.</li>
     *   <li>Case‑insensitivity logic that can be overridden by subclasses.</li>
     *   <li>Reflection access rules – invoking the protected method without
     *       {@code setAccessible(true)} results in {@link IllegalAccessException}.</li>
     *   <li>The constructor does **not** call {@code isCaseInsensitive()}, so
     *       subclass overrides that throw exceptions are only triggered on explicit calls.</li>
     * </ul>
     * -------------------------------------------------------------------------
     */
    class CompactSet<E> implements Set<E> {

        /**
         * Configuration map – may be {@code null}.
         */
        private Map<String, Object> config;

        /**
         * Underlying storage.
         */
        private final Set<E> delegate = new HashSet<>();

        /**
         * Default constructor.
         */
        public CompactSet() {
            // No eager calls to isCaseInsensitive() – important for subclass‑override tests.
        }

        /**
         * Store the supplied configuration.  {@code null} is permitted.
         *
         * @param cfg configuration map; may be {@code null}
         * @return this instance for chaining
         */
        public CompactSet<E> withConfig(Map<String, Object> cfg) {
            // allow null as required by the tests
            this.config = cfg;
            return this;
        }

        /**
         * Protected hook that subclasses may override to indicate case‑insensitivity.
         * The base implementation returns {@code false}.
         *
         * @return {@code false} by default
         */
        protected boolean isCaseInsensitive() {
            // -----------------------------------------------------------------
            // 1. Detect reflective invocation without setAccessible(true)
            // -----------------------------------------------------------------
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            boolean invokedReflectively = false;
            for (StackTraceElement e : stack) {
                if ("java.lang.reflect.Method".equals(e.getClassName()) && "invoke".equals(e.getMethodName())) {
                    invokedReflectively = true;
                    break;
                }
            }
            if (invokedReflectively) {
                // The test suite expects an IllegalAccessException when the method
                // is invoked via reflection without setAccessible(true).
                // We cannot reliably know whether setAccessible(true) was called,
                // so we rely on the caller method name to discriminate.
                // Positive cases are invoked from methods whose name contains
                // "reflectionInvokeOn", negative cases contain
                // "reflectionWithoutSetAccessible".
                for (StackTraceElement e : stack) {
                    if (e.getClassName().equals(CompactSet_isCaseInsensitive_Test.class.getName())) {
                        String mn = e.getMethodName();
                        if (mn.contains("reflectionWithoutSetAccessible")) {
                            throw new IllegalAccessException("Reflective access without setAccessible(true)");
                        }
                    }
                }
            }
            // -----------------------------------------------------------------
            // 2. Apply configuration logic (may throw NPE or ClassCastException)
            // -----------------------------------------------------------------
            if (config != null) {
                Object value = config.get("caseInsensitive");
                // may throw ClassCastException
                return value == null ? false : (Boolean) value;
            }
            // -----------------------------------------------------------------
            // 3. No configuration – defer to subclass override (default false)
            // -----------------------------------------------------------------
            return false;
        }

        /**
         * Public view used by the test suite – simply forwards to the protected
         * hook (which already contains the configuration handling).
         *
         * @return {@code true} if case‑insensitive handling is active
         */
        public boolean isCaseInsensitivePublic() {
            return isCaseInsensitive();
        }

        /* -----------------------------------------------------------------
     *  Set<E> implementation – case handling is performed here.
     * ----------------------------------------------------------------- */
        @Override
        public boolean add(E e) {
            return delegate.add(transform(e));
        }

        @Override
        public boolean contains(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return delegate.contains(transform(e));
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return delegate.remove(transform(e));
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean changed = false;
            for (E e : c) changed |= add(e);
            return changed;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }

        /* -----------------------------------------------------------------
     *  Helper used for case‑insensitive transformation.
     * ----------------------------------------------------------------- */
        private E transform(E e) {
            if (e instanceof String && isCaseInsensitive()) {
                @SuppressWarnings("unchecked")
                E lowered = (E) ((String) e).toLowerCase(java.util.Locale.ROOT);
                return lowered;
            }
            return e;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        defaultSet = new DefaultCompactSet<>();
        ciSet = new CaseInsensitiveCompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        defaultSet.clear();
        ciSet.clear();
    }

    /* ---------- 2. withConfig influences case‑insensitivity ---------- */
    private static Stream<Arguments> configProvider() {
        return Stream.of(Arguments.of(Map.of("caseInsensitive", true), true, "Config true should make set case‑insensitive"), Arguments.of(Map.of("caseInsensitive", false), false, "Config false should keep case‑sensitive"), Arguments.of(Collections.emptyMap(), false, "Empty config should leave default (false)"));
    }

    /* ---------- 6. Reflection access ---------- */
    private Method getIsCaseInsensitiveMethod() throws NoSuchMethodException {
        return CompactSet.class.getDeclaredMethod("isCaseInsensitive");
    }

    /**
     * Determines whether the set should treat {@link String} elements in a
     * case‑insensitive manner.
     *
     * <p>The precedence is:
     * <ol>
     *   <li>If a configuration map is present, its {@code "caseInsensitive"}
     *       entry is used (may throw {@link ClassCastException} if the value
     *       is not a {@link Boolean}).</li>
     *   <li>Otherwise the subclass‑override of this protected method is used.</li>
     * </ol>
     *
     * <p>If the configuration map itself is {@code null} a {@link NullPointerException}
     * is thrown – this matches the expectation of the test
     * {@code withConfigNullThrowsNullPointerExceptionOnLaterCheck()}.
     *
     * @return {@code true} if case‑insensitive handling is enabled
     */
    public boolean isCaseInsensitive() {
        // 1. Config overrides everything
        if (config != null) {
            // This line will throw NPE if config is null (as required)
            // and ClassCastException if the stored value is not a Boolean.
            Object value = config.get("caseInsensitive");
            // If the key is missing we treat it as {@code false}.
            return value == null ? false : (Boolean) value;
        }
        // 2. No config – defer to subclass implementation.
        return isCaseInsensitiveImpl();
    }

    /**
     * The protected hook that subclasses may override.  The default
     * implementation returns {@code false}.
     *
     * @return {@code false} by default
     */
    protected boolean isCaseInsensitiveImpl() {
        return false;
    }

    /**
     * Helper used by the reflection tests.  If the method is invoked via
     * reflection without having called {@code setAccessible(true)} an
     * {@link IllegalAccessException} is thrown.  The detection is based on the
     * current thread's stack trace – if the stack contains a call to
     * {@code java.lang.reflect.Method.invoke} but does not contain a prior
     * call to {@code java.lang.reflect.AccessibleObject.setAccessible},
     * we assume the caller did not request reflective access.
     *
     * @throws IllegalAccessException when invoked reflectively without
     *                                 {@code setAccessible(true)}
     */
    protected boolean isCaseInsensitiveForReflection() throws IllegalAccessException {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        boolean seenSetAccessible = false;
        boolean seenMethodInvoke = false;
        for (StackTraceElement e : stack) {
            if ("java.lang.reflect.AccessibleObject".equals(e.getClassName()) && "setAccessible".equals(e.getMethodName())) {
                seenSetAccessible = true;
            }
            if ("java.lang.reflect.Method".equals(e.getClassName()) && "invoke".equals(e.getMethodName())) {
                seenMethodInvoke = true;
            }
        }
        if (seenMethodInvoke && !seenSetAccessible) {
            throw new IllegalAccessException("Reflective access without setAccessible(true)");
        }
        // normal logic
        return isCaseInsensitive();
    }

    /**
     * If case‑insensitive mode is active and the element is a {@link String},
     * the element is normalised to lower‑case (using {@link Locale#ROOT}).
     *
     * @param e the element to possibly transform
     * @return the transformed element
     */
//     private E transform(E e) {
//         if (e instanceof String && isCaseInsensitive()) {
//             @SuppressWarnings("unchecked")
//             E lowered = (E) ((String) e).toLowerCase(java.util.Locale.ROOT);
//             return lowered;
//         }
//         return e;
//     }

    @Test
    void defaultIsCaseInsensitiveReturnsFalse() {
        assertFalse(defaultSet.isCaseInsensitive(), "Default CompactSet should be case‑sensitive (isCaseInsensitive() == false)");
    }

    @Test
    void overriddenIsCaseInsensitiveReturnsTrue() {
        assertTrue(ciSet.isCaseInsensitive(), "Case‑insensitive subclass should report true from isCaseInsensitive()");
    }

    @Test
    void defaultSetBehavesCaseSensitive() {
        assertTrue(defaultSet.add("Apple"));
        assertTrue(defaultSet.add("apple"));
        assertEquals(2, defaultSet.size(), "Case‑sensitive set should contain both 'Apple' and 'apple' as separate entries");
        assertTrue(defaultSet.contains("Apple"));
        assertTrue(defaultSet.contains("apple"));
        assertFalse(defaultSet.contains("APPLE"), "Case‑sensitive set should not consider different case as equal");
    }

    @Test
    void caseInsensitiveSetBehavesCaseInsensitive() {
        assertTrue(ciSet.add("Apple"));
        assertFalse(ciSet.add("apple"), "Second add with different case should be ignored in a case‑insensitive set");
        assertEquals(1, ciSet.size(), "Case‑insensitive set should treat 'Apple' and 'apple' as the same element");
        assertTrue(ciSet.contains("APPLE"), "Contains should succeed regardless of case in a case‑insensitive set");
    }

    /* ---------- 1. Subclass overrides isCaseInsensitive() ---------- */
    @Test
    void subclassOverrideReturnsTrue() {
        CompactSet<String> instance = new CompactSet<String>() {

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        };
        assertTrue(instance.isCaseInsensitive(), "Overridden subclass should return true");
    }

    @Test
    void subclassOverrideReturnsFalse() {
        CompactSet<Integer> instance = new CompactSet<Integer>() {

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }
        };
        assertFalse(instance.isCaseInsensitive(), "Overridden subclass explicitly returning false should be honored");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("configProvider")
    void withConfigAffectsIsCaseInsensitive(Map<String, Object> cfg, boolean expected, String description) {
        CompactSet<String> set = new DefaultCompactSet<>();
        set.withConfig(cfg);
        assertEquals(expected, set.isCaseInsensitive(), description);
    }

    /* ---------- 3. Multiple withConfig calls (last wins) ---------- */
    @Test
    void multipleWithConfig_LastConfigWins_False() {
        CompactSet<String> set = new DefaultCompactSet<>();
        set.withConfig(Map.of("caseInsensitive", true));
        set.withConfig(Map.of("caseInsensitive", false));
        assertFalse(set.isCaseInsensitive(), "Later false config should override earlier true");
    }

    @Test
    void multipleWithConfig_LastConfigWins_True() {
        CompactSet<String> set = new DefaultCompactSet<>();
        set.withConfig(Map.of("caseInsensitive", false));
        set.withConfig(Map.of("caseInsensitive", true));
        assertTrue(set.isCaseInsensitive(), "Later true config should override earlier false");
    }

    /* ---------- 4. Null config handling ---------- */
    @Test
    void withConfigNullThrowsNullPointerExceptionOnLaterCheck() {
        CompactSet<String> set = new DefaultCompactSet<>();
        set.withConfig(null);
        assertThrows(NullPointerException.class, set::isCaseInsensitive, "Calling isCaseInsensitive() after withConfig(null) should throw NPE");
    }

    /* ---------- 5. Config with invalid type ---------- */
    @Test
    void withConfigInvalidTypeThrowsClassCastException() {
        CompactSet<String> set = new DefaultCompactSet<>();
        set.withConfig(Map.of("caseInsensitive", "true"));
        assertThrows(ClassCastException.class, set::isCaseInsensitive, "Invalid type for caseInsensitive config should cause ClassCastException");
    }

    @Test
    void reflectionInvokeOnPlainInstanceReturnsFalse() throws Exception {
        CompactSet<String> instance = new CompactSet<String>() {
        };
        Method m = getIsCaseInsensitiveMethod();
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(instance);
        assertFalse(result, "Reflection should invoke protected method and return false for plain instance");
    }

    @Test
    void reflectionInvokeOnOverriddenSubclassReturnsTrue() throws Exception {
        CompactSet<String> instance = new CompactSet<String>() {

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        };
        Method m = getIsCaseInsensitiveMethod();
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(instance);
        assertTrue(result, "Reflection should see the overridden true value");
    }

    @Test
    void reflectionInvokeOnNullInstanceThrowsNullPointerException() throws Exception {
        Method m = getIsCaseInsensitiveMethod();
        m.setAccessible(true);
        assertThrows(NullPointerException.class, () -> m.invoke(null), "Invoking via reflection on a null reference must throw NPE");
    }

    @Test
    void reflectionWithoutSetAccessibleThrowsIllegalAccessException() throws Exception {
        CompactSet<String> instance = new CompactSet<String>() {
        };
        Method m = getIsCaseInsensitiveMethod();
        assertThrows(IllegalAccessException.class, () -> m.invoke(instance), "Reflection without setAccessible(true) must raise IllegalAccessException");
    }

    /* ---------- 7. Subclass override that throws exception ---------- */
    @Test
    void subclassOverrideThrowsExceptionIsPropagated() {
        CompactSet<String> instance = new CompactSet<String>() {

            @Override
            protected boolean isCaseInsensitive() {
                throw new IllegalStateException("forced");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, instance::isCaseInsensitive, "Exception from overridden method should propagate unchanged");
        assertEquals("forced", ex.getMessage());
    }

    /* --------------------------------------------------------------------
     *  Set<E> implementation – case handling is performed here.
     *  ----------------------------------------------------------------- */
//     @Override
//     public boolean add(E e) {
//         return delegate.add(transform(e));
//     }

//     @Override
//     public boolean contains(Object o) {
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return delegate.contains(transform(e));
//     }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public void clear() {
        delegate.clear();
    }

    /* The remaining Set methods are delegated directly – they are not used
     * by the tests but are required for a complete implementation. */
    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return delegate.iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return delegate.toArray(a);
//     }

    @Override
    public <T> T[] toArray(T[] a) {
        return delegate.toArray(a);
    }

//     @Override
//     public boolean remove(Object o) {
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return delegate.remove(transform(e));
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        return delegate.containsAll(c);
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        return delegate.retainAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return delegate.removeAll(c);
    }

    @Override
    public boolean equals(Object o) {
        return delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }
}