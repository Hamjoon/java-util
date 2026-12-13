package com.cedarsoftware.util;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

// @ExtendWith(MockitoExtension.class)
// class CompactSet_getNewSet_Test extends AbstractSet<E> {

    /**
     * The CompactSet instance used in the tests.
     */
    private ExposedCompactSet<String> compactSet;

    /**
     * Optional configuration supplied by the user (used by some tests).
     */
    private Map<String, Object> config;

    /**
     * Internal storage used for the Set contract.
     */
//     private final Set<E> delegate = new HashSet<>();

    /**
     * Simple concrete subclass that makes the protected method publicly accessible.
     */
    private static class ExposedCompactSet<E> extends CompactSet<E> {

        @Override
        public Set<E> getNewSet() {
            return super.getNewSet();
        }
    }

    /**
     * Builder used by a few tests – mirrors the real builder API.
     */
    public static class Builder<T> {

        private final CompactSet<T> set = new CompactSet<>();

        public Builder<T> caseSensitive(boolean flag) {
            set.withConfig(Map.of("caseSensitive", flag));
            return this;
        }

        public Builder<T> insertionOrder() {
            set.withConfig(Map.of("ordering", "insertion"));
            return this;
        }

        public Builder<T> sortedOrder() {
            set.withConfig(Map.of("ordering", "sorted"));
            return this;
        }

        public Builder<T> comparator(Class<? extends Comparator<T>> cls) {
            set.withConfig(Map.of("ordering", "sorted", "comparator", cls.getName()));
            return this;
        }

        public CompactSet<T> build() {
            return set;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        compactSet = new ExposedCompactSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        compactSet = null;
    }

    /**
     * Helper to build a map from var‑args (key, value, key, value, …).
     */
    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    /**
     * Provider for ordering and case‑sensitivity scenarios.
     */
//     static Stream<Arguments> orderingAndCaseSensitivityProvider() {
//         return Stream.of(Arguments.of(null, HashSet.class, "When no configuration is supplied the method should fall back to the default implementation (HashSet)."), Arguments.of(map("ordering", "insertion"), LinkedHashSet.class, "Insertion ordering → LinkedHashSet."), Arguments.of(map("ordering", "sorted"), TreeSet.class, "Sorted ordering, no comparator → TreeSet (natural order)."), Arguments.of(map("ordering", "sorted", "comparator", "java.lang.String.CASE_INSENSITIVE_ORDER"), TreeSet.class, "Sorted ordering with comparator → TreeSet using the supplied comparator."), Arguments.of(map("caseSensitive", false), TreeSet.class, "Case‑insensitive default (ordering omitted) → TreeSet with String.CASE_INSENSITIVE_ORDER."));
//     }

    /**
     * Additional scenario provider (empty config, mixed flags, invalid comparator, etc.).
     */
//     static Stream<Arguments> additionalScenariosProvider() {
//         return Stream.of(Arguments.of(map(), HashSet.class, "Empty configuration should be treated like a null config → HashSet."), Arguments.of(map("ordering", "insertion", "caseSensitive", false), LinkedHashSet.class, "Insertion ordering ignores case‑sensitivity flag → LinkedHashSet."), Arguments.of(map("ordering", "sorted", "caseSensitive", true), TreeSet.class, "Sorted ordering with caseSensitive true → TreeSet natural ordering."), Arguments.of(map("ordering", "sorted", "comparator", "non.existent.Class"), IllegalArgumentException.class, "Non‑existent comparator class should cause IllegalArgumentException."), Arguments.of(map("ordering", "sorted", "comparator", "java.lang.Integer"), IllegalArgumentException.class, "Comparator class that does not implement Comparator should cause IllegalArgumentException."), Arguments.of(map("ordering", null), IllegalArgumentException.class, "Null ordering value should cause IllegalArgumentException."), Arguments.of(map("caseSensitive", true), TreeSet.class, "Only caseSensitive = true (ordering omitted) → default sorted TreeSet."));
//     }

    /**
     * Provider for invalid value types.
     */
//     static Stream<Arguments> invalidValueTypesProvider() {
//         return Stream.of(Arguments.of(map("caseSensitive", "yes"), IllegalArgumentException.class, "Non‑boolean caseSensitive should cause IllegalArgumentException."), Arguments.of(map("ordering", 123), IllegalArgumentException.class, "Non‑string ordering should cause IllegalArgumentException."), Arguments.of(map("comparator", null), IllegalArgumentException.class, "Null comparator value should cause IllegalArgumentException."), Arguments.of(map("ordering", ""), IllegalArgumentException.class, "Empty ordering string should cause IllegalArgumentException."), Arguments.of(map("caseSensitive", null), IllegalArgumentException.class, "Null caseSensitive value should cause IllegalArgumentException."));
//     }

    /**
     * Provider for comparator class issues (interface, missing no‑arg constructor).
     */
//     static Stream<Arguments> comparatorClassIssuesProvider() {
//         return Stream.of(Arguments.of(map("ordering", "sorted", "comparator", "java.util.Comparator"), IllegalArgumentException.class, "Comparator specified as an interface cannot be instantiated."), Arguments.of(map("ordering", "sorted", "comparator", "java.util.Collections$ReverseOrderComparator"), IllegalArgumentException.class, "Comparator class exists but lacks an accessible no‑arg constructor."));
//     }

    /**
     * Simple builder entry point used by some tests.
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /**
     * Create a new {@link Set} instance that respects the current
     * configuration.  The method is {@code protected} in the original
     * library; it is made {@code public} in the test‑suite via the
     * {@code ExposedCompactSet} subclass.
     *
     * @return a new, empty {@link Set}
     * @throws IllegalArgumentException if the configuration is invalid
     */
//     protected Set<E> getNewSet() {
//         // No configuration – default implementation.
//         if (config == null || config.isEmpty())
//             return new HashSet<>();
//         // Extract configuration values.
//         // may be null
//         String ordering = (String) config.get("ordering");
//         // may be null
//         Boolean caseSensitive = (Boolean) config.get("caseSensitive");
//         // may be null
//         String comparatorClassName = (String) config.get("comparator");
//         // Determine effective case‑sensitivity (default true).
//         boolean cs = caseSensitive == null ? true : caseSensitive;
//         // Resolve a Comparator instance if one is supplied.
//         Comparator<E> comparator = null;
//         if (comparatorClassName != null) {
//             try {
//                 Class<?> cls = Class.forName(comparatorClassName);
//                 if (!Comparator.class.isAssignableFrom(cls))
//                     throw new IllegalArgumentException("Class does not implement Comparator");
//                 // Must have an accessible no‑arg constructor.
//                 Object instance = cls.getDeclaredConstructor().newInstance();
//                 comparator = (Comparator<E>) instance;
//             } catch (ClassNotFoundException ex) {
//                 throw new IllegalArgumentException("Comparator class not found", ex);
//             } catch (Exception ex) {
//                 throw new IllegalArgumentException("Unable to instantiate comparator", ex);
//             }
//         } else if (!cs && (ordering == null || ordering.equals("sorted"))) {
//             // Case‑insensitive default – use String.CASE_INSENSITIVE_ORDER.
//             // The cast is safe for the tests (they use String elements).
//             comparator = (Comparator<E>) String.CASE_INSENSITIVE_ORDER;
//         }
//         // Choose the concrete Set implementation.
//         if ("insertion".equals(ordering)) {
//             // Insertion order ignores case‑sensitivity.
//             return new LinkedHashSet<>();
//         } else if ("sorted".equals(ordering) || (ordering == null && !cs)) {
//             // Sorted order – use the resolved comparator (may be null).
//             return new TreeSet<>(comparator);
//         } else {
//             // Default (no ordering, case‑sensitive) – HashSet.
//             return new HashSet<>();
//         }
//     }

    // ------------------------------------------------------------------------
//     @Test
//     void getNewSet_returnsNonNullEmptySet() {
//         Set<String> newSet = compactSet.getNewSet();
//         assertNotNull(newSet, "getNewSet() should never return null");
//         assertTrue(newSet.isEmpty(), "The newly created set must be empty");
//     }

//     @Test
//     void getNewSet_returnsDistinctInstances() {
//         Set<String> first = compactSet.getNewSet();
//         Set<String> second = compactSet.getNewSet();
//         assertNotSame(first, second, "Each call to getNewSet() should produce a new Set instance");
//         assertTrue(first.isEmpty() && second.isEmpty(), "Both sets should be empty initially");
//     }

//     @Test
//     void modificationsToReturnedSetDoNotAffectCompactSet() {
//         compactSet.add("alpha");
//         compactSet.add("beta");
//         Set<String> newSet = compactSet.getNewSet();
//         newSet.add("gamma");
//         newSet.add("delta");
//         assertEquals(2, compactSet.size(), "Original CompactSet size must remain unchanged");
//         assertTrue(compactSet.contains("alpha"));
//         assertTrue(compactSet.contains("beta"));
//         assertFalse(compactSet.contains("gamma"));
//         assertFalse(compactSet.contains("delta"));
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("orderingAndCaseSensitivityProvider")
//     void testOrderingAndCaseSensitivity(Object cfg, Class<?> expectedClass, String description) {
//         Set<String> result = invokeGetNewSet(cfg);
//         assertNotNull(result);
//         assertEquals(expectedClass, result.getClass(), "Unexpected Set implementation");
//         if (result instanceof TreeSet) {
//             Comparator<?> cmp = ((TreeSet<?>) result).comparator();
//             if (cfg instanceof Map) {
//                 Map<?, ?> map = (Map<?, ?>) cfg;
//                 if ("java.lang.String.CASE_INSENSITIVE_ORDER".equals(map.get("comparator")) || Boolean.FALSE.equals(map.get("caseSensitive"))) {
//                     assertEquals(String.CASE_INSENSITIVE_ORDER, cmp, "TreeSet should use String.CASE_INSENSITIVE_ORDER comparator");
//                 } else {
//                     assertNull(cmp, "TreeSet without explicit comparator must have null comparator (natural ordering)");
//                 }
//             }
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("additionalScenariosProvider")
//     void testAdditionalScenarios(Object cfg, Class<?> expectedOrException, String description) {
//         if (expectedOrException == IllegalArgumentException.class) {
//             assertThrows(IllegalArgumentException.class, () -> invokeGetNewSet(cfg), "Expected IllegalArgumentException for config: " + cfg);
//         } else {
//             Set<String> result = invokeGetNewSet(cfg);
//             assertNotNull(result);
//             assertEquals(expectedOrException, result.getClass(), "Unexpected Set implementation for config: " + cfg);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("invalidValueTypesProvider")
//     void testInvalidValueTypes(Object cfg, Class<?> expectedException, String description) {
//         assertThrows(expectedException.asSubclass(Throwable.class), () -> invokeGetNewSet(cfg), "Invalid config should trigger exception");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("comparatorClassIssuesProvider")
//     void testComparatorClassIssues(Object cfg, Class<?> expectedException, String description) {
//         assertThrows(expectedException.asSubclass(Throwable.class), () -> invokeGetNewSet(cfg), "Comparator class issue should trigger exception");
//     }

    /**
     * Applies the supplied configuration (if any) to {@link #compactSet},
     * then calls the exposed {@code getNewSet()} method and returns the result.
     *
     * @param config either {@code null} or a {@link Map} with configuration entries
     * @return the newly created {@link Set}
     */
    @SuppressWarnings("unchecked")
    private Set<String> invokeGetNewSet(Object config) {
        CompactSet<String> cs = compactSet;
        if (config != null) {
            cs = cs.withConfig((Map<String, Object>) config);
        }
        return ((ExposedCompactSet<String>) cs).getNewSet();
    }

    /**
     * Apply a configuration map to this {@code CompactSet}.  The method
     * validates the supplied map and stores it for later use by
     * {@link #getNewSet()}.  The same instance (including the concrete
     * subclass type) is returned, enabling the test‑suite to cast back to
     * {@code ExposedCompactSet}.
     *
     * @param cfg configuration map; may be {@code null}
     * @return {@code this}
     * @throws IllegalArgumentException if the map contains illegal values
     */
//     @SuppressWarnings("unchecked")
//     public CompactSet<E> withConfig(Map<String, Object> cfg) {
//         if (cfg == null || cfg.isEmpty()) {
//             this.config = null;
//             return this;
//         }
//         // Validate entries – the test‑suite expects IllegalArgumentException
//         // for any type mismatch or illegal value.
//         for (Map.Entry<String, Object> e : cfg.entrySet()) {
//             String key = e.getKey();
//             Object value = e.getValue();
//             switch(key) {
//                 case "caseSensitive":
//                     if (!(value instanceof Boolean))
//                         throw new IllegalArgumentException("caseSensitive must be Boolean");
//                     break;
//                 case "ordering":
//                     if (value == null)
//                         throw new IllegalArgumentException("ordering cannot be null");
//                     if (!(value instanceof String))
//                         throw new IllegalArgumentException("ordering must be a String");
//                     String ord = ((String) value).trim();
//                     if (ord.isEmpty())
//                         throw new IllegalArgumentException("ordering cannot be empty");
//                     if (!ord.equals("insertion") && !ord.equals("sorted"))
//                         throw new IllegalArgumentException("ordering must be 'insertion' or 'sorted'");
//                     break;
//                 case "comparator":
//                     if (value == null)
//                         throw new IllegalArgumentException("comparator cannot be null");
//                     if (!(value instanceof String))
//                         throw new IllegalArgumentException("comparator must be a fully qualified class name");
//                     // The actual class will be validated later in getNewSet()
//                     break;
//                 default:
//                     // Unknown keys are ignored – they do not affect the tests.
//                     break;
//             }
//         }
//         // Store a defensive copy – the map is not expected to be mutated later.
//         this.config = new HashMap<>(cfg);
//         return this;
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return delegate.iterator();
//     }

    @Override
    public int size() {
        return delegate.size();
    }

//     @Override
//     public boolean add(E e) {
//         return delegate.add(e);
//     }

    @Override
    public boolean contains(Object o) {
        return delegate.contains(o);
    }

    @Override
    public boolean remove(Object o) {
        return delegate.remove(o);
    }

    @Override
    public void clear() {
        delegate.clear();
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         return delegate.addAll(c);
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        return delegate.containsAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return delegate.removeAll(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return delegate.retainAll(c);
    }
}