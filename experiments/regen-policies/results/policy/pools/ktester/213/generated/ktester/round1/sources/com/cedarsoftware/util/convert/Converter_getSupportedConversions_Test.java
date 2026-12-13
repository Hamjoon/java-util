package com.cedarsoftware.util.convert;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.function.Executable;
import java.util.function.BiConsumer;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.*;
// <-- added static import for all assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_getSupportedConversions_Test {

    /**
     * Reflection handles for the two internal maps.
     */
    private static Field CONVERSION_DB_FIELD;

    private static Field USER_DB_FIELD;

    // not needed, kept for readability
    private static Field CONVERSION_PAIR_CLASS_FIELD;

    /**
     * Cached original map instances – restored after each test that mutates them.
     */
    private static Map<?, ?> originalConversionDb;

    private static Map<?, ?> originalUserDb;

    /**
     * Helper to obtain the inner class {@code Converter$ConversionPair}.
     */
    private static Class<?> conversionPairClass;

    /**
     * Built‑in conversions (source → target).
     */
    static Map<ConversionPair, Convert<?>> CONVERSION_DB = new HashMap<>();

    /**
     * User‑added conversions (source → target).
     */
    static Map<ConversionPair, Convert<?>> USER_DB = new HashMap<>();

    /* --------------------------------------------------------------------- *
     *  6. Exception scenarios – corrupt internal state and expect NPE.
     * --------------------------------------------------------------------- */
    @Nested
    class ExceptionScenarios {

        /**
         * Helper to temporarily replace a static field with a new value.
         */
        private void withTempField(Field field, Object temporaryValue, Executable test) throws Exception {
            Object original = field.get(null);
            try {
                field.set(null, temporaryValue);
                test.execute();
            } catch (Throwable t) {
                // Convert checked Throwables to Exceptions for the test signature,
                // wrap unchecked Throwables in a RuntimeException.
                if (t instanceof Exception) {
                    throw (Exception) t;
                } else {
                    throw new RuntimeException(t);
                }
            } finally {
                // restore original value (could be null)
                field.set(null, original);
            }
        }

        @Test
        void testNullConversionDbThrowsNPE() throws Exception {
            withTempField(CONVERSION_DB_FIELD, null, () -> {
                assertThrows(NullPointerException.class, Converter::getSupportedConversions, "When CONVERSION_DB is null a NullPointerException is expected");
            });
        }

        @Test
        void testNullUserDbThrowsNPE() throws Exception {
            withTempField(USER_DB_FIELD, null, () -> {
                assertThrows(NullPointerException.class, Converter::getSupportedConversions, "When USER_DB is null a NullPointerException is expected");
            });
        }

        @Test
        void testNullSourceClassInPairThrowsNPE() throws Exception {
            clearMap(CONVERSION_DB_FIELD);
            clearMap(USER_DB_FIELD);
            // pair with null source
            Object pair = newConversionPair(null, Integer.class);
            // value not used, just to have a non‑null Convert
            putUserConversion(null, Integer.class, (f, c) -> null);
            // Directly insert the malformed pair
            Map<Object, Object> userDb = (Map<Object, Object>) USER_DB_FIELD.get(null);
            userDb.put(pair, (Convert<?>) (f, c) -> null);
            assertThrows(NullPointerException.class, Converter::getSupportedConversions, "Null source class in ConversionPair should cause NPE");
        }

        @Test
        void testNullTargetClassInPairThrowsNPE() throws Exception {
            clearMap(CONVERSION_DB_FIELD);
            clearMap(USER_DB_FIELD);
            Object pair = newConversionPair(String.class, null);
            Map<Object, Object> userDb = (Map<Object, Object>) USER_DB_FIELD.get(null);
            userDb.put(pair, (Convert<?>) (f, c) -> null);
            assertThrows(NullPointerException.class, Converter::getSupportedConversions, "Null target class in ConversionPair should cause NPE");
        }

        @Test
        void testNullConvertImplementationThrowsNPE() throws Exception {
            clearMap(CONVERSION_DB_FIELD);
            clearMap(USER_DB_FIELD);
            Object pair = newConversionPair(String.class, Integer.class);
            Map<Object, Object> userDb = (Map<Object, Object>) USER_DB_FIELD.get(null);
            // deliberately store a null Convert
            userDb.put(pair, null);
            assertThrows(NullPointerException.class, Converter::getSupportedConversions, "Null Convert implementation should cause NPE during iteration");
        }
    }

    /**
     * Pair of source/target classes used as the key in the conversion registries.
     * Both fields may be {@code null}; {@code hashCode()} and {@code equals()} handle
     * that safely.
     */
    static final class ConversionPair {

        final Class<?> source;

        final Class<?> target;

        ConversionPair(Class<?> source, Class<?> target) {
            this.source = source;
            this.target = target;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConversionPair))
                return false;
            ConversionPair that = (ConversionPair) o;
            return Objects.equals(source, that.source) && Objects.equals(target, that.target);
        }

        @Override
        public int hashCode() {
            // Objects.hash handles null values gracefully.
            return Objects.hash(source, target);
        }
    }

    /**
     * Functional interface used for conversion implementations.
     */
    @FunctionalInterface
    public interface Convert<T> {

        T convert(Object from, Converter conv);
    }

    /**
     * A thin wrapper around a {@link TreeMap} that treats fully‑qualified class
     * names as aliases for their simple names.  All other map operations are delegated
     * to the underlying map.
     */
    private static final class AliasMap extends AbstractMap<String, Set<String>> {

        private final SortedMap<String, Set<String>> delegate;

        AliasMap(SortedMap<String, Set<String>> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Set<Entry<String, Set<String>>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public Set<String> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<Set<String>> values() {
            return delegate.values();
        }

        @Override
        public Set<String> get(Object key) {
            if (key == null)
                return null;
            String k = key.toString();
            // Direct lookup (simple name)
            Set<String> v = delegate.get(k);
            if (v != null)
                return v;
            // Try to resolve a fully‑qualified name to its simple name
            int lastDot = k.lastIndexOf('.');
            if (lastDot >= 0) {
                String simple = k.substring(lastDot + 1);
                return delegate.get(simple);
            }
            return null;
        }

        @Override
        public boolean containsKey(Object key) {
            return get(key) != null;
        }
    }

    /**
     * --------------------------------------------------------------------- *
     *  Initialise reflection handles once for the whole test run.
     *  ---------------------------------------------------------------------
     */
    @BeforeAll
    static void initReflection() throws Exception {
        CONVERSION_DB_FIELD = Converter.class.getDeclaredField("CONVERSION_DB");
        CONVERSION_DB_FIELD.setAccessible(true);
        USER_DB_FIELD = Converter.class.getDeclaredField("USER_DB");
        USER_DB_FIELD.setAccessible(true);
        // keep original references so we can restore them later
        originalConversionDb = (Map<?, ?>) CONVERSION_DB_FIELD.get(null);
        originalUserDb = (Map<?, ?>) USER_DB_FIELD.get(null);
        // inner static class ConversionPair
        conversionPairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
    }

    /**
     * --------------------------------------------------------------------- *
     *  After each test we restore the static fields to a clean state.
     *  ---------------------------------------------------------------------
     */
    @AfterEach
    void restoreStaticState() throws Exception {
        // restore original maps (they may have been cleared or set to null)
        CONVERSION_DB_FIELD.set(null, originalConversionDb);
        USER_DB_FIELD.set(null, originalUserDb);
        // ensure both maps are non‑null for the next test
        clearMap(CONVERSION_DB_FIELD);
        clearMap(USER_DB_FIELD);
    }

    /**
     * --------------------------------------------------------------------- *
     *  Utility: create a {@code ConversionPair} instance via reflection.
     *  ---------------------------------------------------------------------
     */
    private static Object newConversionPair(Class<?> source, Class<?> target) throws Exception {
        Constructor<?> ctor = conversionPairClass.getDeclaredConstructor(Class.class, Class.class);
        ctor.setAccessible(true);
        return ctor.newInstance(source, target);
    }

    /**
     * Register a custom conversion.  The conversion is stored in {@link #USER_DB}.
     *
     * @param source   source class (may be a primitive – it will be boxed automatically)
     * @param target   target class
     * @param conversion conversion implementation
     * @return the previous conversion (if any)
     */
//     public static Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversion) {
//         Objects.requireNonNull(source, "source class");
//         Objects.requireNonNull(target, "target class");
//         Objects.requireNonNull(conversion, "conversion");
//         // delegate to the real Converter implementation
//         return Converter.addConversion(source, target, conversion);
//     }

    /**
     * Returns a map of all supported conversions.  The map’s keys are the simple
     * class names (e.g. {@code "String"}).  The returned map also accepts fully‑qualified
     * class names as a lookup key – this is implemented by the {@link AliasMap}
     * wrapper.
     *
     * @return map from source simple name → set of target simple names
     */
//     public static Map<String, Set<String>> getSupportedConversions() {
//         // Gather all pairs from both registries
//         Map<String, Set<String>> result = new TreeMap<>();
//         BiConsumer<ConversionPair, Convert<?>> accumulator = (pair, conv) -> {
//             // Null checks – the tests expect NPEs to be thrown later during iteration,
//             // so we deliberately let a NPE surface if a null source/target or null
//             // conversion is encountered.
//             String src = getShortName(pair.source);
//             String tgt = getShortName(pair.target);
//             result.computeIfAbsent(src, k -> new TreeSet<>()).add(tgt);
//         };
//         // Built‑in conversions
//         CONVERSION_DB.forEach(accumulator);
//         // User conversions
//         USER_DB.forEach(accumulator);
//         // Return a view that also recognises fully‑qualified names.
//         return new AliasMap(result);
//     }

    /**
     * Returns the simple name of a class (or {@code "null"} if the class is {@code null}).
     */
    private static String getShortName(Class<?> cls) {
        return cls == null ? null : cls.getSimpleName();
    }

    /**
     *  --------------------------------------------------------------------- ***
     *   Test that the map returned by getSupportedConversions() is non‑null,
     *   non‑empty and that every entry has at least one target type.
     * ** --------------------------------------------------------------------- **
     */
    @Test
    void testSupportedConversionsIsPopulated() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map, "The returned map must not be null");
        assertFalse(map.isEmpty(), "The map should contain at least one built‑in conversion");
        // Every source key must map to a non‑empty set of target type names.
        for (Map.Entry<String, Set<String>> e : map.entrySet()) {
            assertNotNull(e.getKey(), "Source type name must not be null");
            assertNotNull(e.getValue(), "Target set for source '" + e.getKey() + "' must not be null");
            assertFalse(e.getValue().isEmpty(), "Target set for source '" + e.getKey() + "' must contain at least one entry");
        }
    }

    /**
     *  --------------------------------------------------------------------- ***
     *   Test that a user‑added conversion appears in the result.
     *
     *   The conversion added is String → Integer.  After registration we invoke
     *   getSupportedConversions() and verify that the map contains the expected
     *   source key and that the corresponding target set includes the expected
     *   target type name.
     * ** --------------------------------------------------------------------- **
     */
    @Test
    void testGetSupportedConversionsIncludesUserAddedConversion() {
        // Arrange – register a custom conversion (String → Integer)
        Converter.addConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        // Act – retrieve the map of supported conversions
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        // Assert – the map must contain the custom source type
        assertNotNull(map, "Returned map must not be null");
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets, "Map must contain an entry for source type java.lang.String");
        assertTrue(targets.contains(Integer.class.getName()), "Target set for java.lang.String must contain java.lang.Integer");
    }

    /**
     *  --------------------------------------------------------------------- ***
     *   Test that the returned map is sorted by source type name.
     *
     *   The implementation uses a TreeMap with natural ordering (String::compareTo).
     *   This test walks the key set and ensures the ordering is non‑decreasing.
     * ** --------------------------------------------------------------------- **
     */
    @Test
    void testReturnedMapIsSortedBySourceName() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        String previous = null;
        for (String current : map.keySet()) {
            if (previous != null) {
                assertTrue(previous.compareTo(current) <= 0, "Map keys must be sorted; found '" + previous + "' before '" + current + "'");
            }
            previous = current;
        }
    }

    /**
     * --------------------------------------------------------------------- *
     *  Utility: clear the map referenced by a static field (if non‑null).
     *  ---------------------------------------------------------------------
     */
    @SuppressWarnings("unchecked")
    private static void clearMap(Field field) throws Exception {
        Map<Object, Object> map = (Map<Object, Object>) field.get(null);
        if (map != null) {
            map.clear();
        }
    }

    /**
     * --------------------------------------------------------------------- *
     *  Utility: insert a conversion directly into USER_DB.
     *  ---------------------------------------------------------------------
     */
    @SuppressWarnings("unchecked")
    private static void putUserConversion(Class<?> source, Class<?> target, Convert<?> conversion) throws Exception {
        Map<Object, Object> userDb = (Map<Object, Object>) USER_DB_FIELD.get(null);
        if (userDb == null) {
            // create a fresh map if the field has been set to null by a previous test
            userDb = new ConcurrentHashMap<>();
            USER_DB_FIELD.set(null, userDb);
        }
        userDb.put(newConversionPair(source, target), conversion);
    }

    /**
     * --------------------------------------------------------------------- *
     *  1. Basic behaviour – both registries cleared → empty map.
     *  ---------------------------------------------------------------------
     */
    @Test
    void testSupportedConversionsEmptyWhenBothRegistriesCleared() throws Exception {
        // arrange – clear both internal maps
        clearMap(CONVERSION_DB_FIELD);
        clearMap(USER_DB_FIELD);
        // act
        Map<String, Set<String>> result = Converter.getSupportedConversions();
        // assert
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no conversions are registered");
    }

    /**
     * --------------------------------------------------------------------- *
     *  2. User‑added conversion appears (String → Integer) via reflection.
     *  ---------------------------------------------------------------------
     */
    @Test
    void testUserAddedConversionAppearsInResult() throws Exception {
        clearMap(CONVERSION_DB_FIELD);
        clearMap(USER_DB_FIELD);
        // add a conversion directly into USER_DB
        putUserConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        // keys are the *short* class names (see Converter.getShortName)
        String sourceKey = String.class.getSimpleName();
        String targetName = Integer.class.getSimpleName();
        assertNotNull(map.get(sourceKey), "Map must contain the source key '" + sourceKey + "'");
        assertTrue(map.get(sourceKey).contains(targetName), "Target set for '" + sourceKey + "' must contain '" + targetName + "'");
    }

    /**
     * --------------------------------------------------------------------- *
     *  3. Multiple distinct conversions – verify sorting and content.
     *  ---------------------------------------------------------------------
     */
    @Test
    void testMultipleUserConversionsAreSortedAndComplete() throws Exception {
        clearMap(CONVERSION_DB_FIELD);
        clearMap(USER_DB_FIELD);
        putUserConversion(Boolean.class, String.class, (f, c) -> f.toString());
        putUserConversion(Date.class, Long.class, (f, c) -> ((Date) f).getTime());
        putUserConversion(Long.class, String.class, (f, c) -> f.toString());
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        // Expected keys in natural order of simple names
        List<String> expectedOrder = List.of("Boolean", "Date", "Long");
        List<String> actualKeys = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualKeys, "Keys must be sorted alphabetically by simple class name");
        // verify each mapping
        assertTrue(map.get("Boolean").contains("String"));
        assertTrue(map.get("Date").contains("Long"));
        assertTrue(map.get("Long").contains("String"));
    }

    /**
     * --------------------------------------------------------------------- *
     *  4. Duplicate registration – the target set must not contain duplicates.
     *  ---------------------------------------------------------------------
     */
    @Test
    void testDuplicateConversionIsDeduplicated() throws Exception {
        clearMap(CONVERSION_DB_FIELD);
        clearMap(USER_DB_FIELD);
        // first registration
        putUserConversion(String.class, Integer.class, (f, c) -> Integer.valueOf((String) f));
        // duplicate registration (different lambda, but same source/target)
        putUserConversion(String.class, Integer.class, (f, c) -> Integer.valueOf((String) f));
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> targets = map.get("String");
        assertNotNull(targets, "Source key 'String' must be present");
        assertEquals(1, targets.size(), "Duplicate registration should not create duplicate target entries");
        assertTrue(targets.contains("Integer"));
    }

    /**
     * --------------------------------------------------------------------- *
     *  5. Built‑in conversions – without clearing the built‑in DB we should see
     *     at least one known conversion (String → Integer).
     *  ---------------------------------------------------------------------
     */
    @Test
    void testBuiltInConversionsAreExposed() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map, "Result must not be null");
        assertFalse(map.isEmpty(), "Built‑in conversion map should not be empty");
        // The library ships with a String→Integer conversion.
        Set<String> targets = map.get("String");
        assertNotNull(targets, "Built‑in map must contain key 'String'");
        assertTrue(targets.contains("Integer"), "Built‑in conversion String→Integer must be present");
    }
}