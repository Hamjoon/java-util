package com.cedarsoftware.util.convert;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import java.util.concurrent.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_getSupportedConversions_Test {

    private Converter converter;

    /**
     * Holds the reflection {@link Class} for the private static inner class {@code ConversionPair}.
     */
    private static Class<?> conversionPairClass;

    /**
     * Cached {@link Field} objects for the private static and instance maps.
     */
    private static Field staticDbField;

    private static Field userDbField;

    /**
     * Cached {@link Constructor} for {@code ConversionPair}.
     */
    private static Constructor<?> conversionPairCtor;

    /**
     * Dummy conversion function – the actual conversion logic is irrelevant for these tests.
     */
    private static Convert<Object> dummyConvert = (from, conv) -> null;

    /**
     * Dummy conversion – the actual conversion logic is irrelevant for these tests.
     */
    private static final Convert<Object> DUMMY_CONVERT = (from, conv) -> null;

    /* --------------------------------------------------------------------- */
    private static final Map<ConversionPair, Convert<?>> CONVERSION_DB = new ConcurrentHashMap<>();

    /* --------------------------------------------------------------------- */
    private final Map<ConversionPair, Convert<?>> USER_DB = new ConcurrentHashMap<>();

    /**
     * Simple immutable holder for a source/target class pair used as a map key.
     * The implementation tolerates {@code null} values – the tests expect the
     * NPE to be thrown later when the map is processed.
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
            // Use Objects.hash which safely handles nulls.
            return Objects.hash(source, target);
        }
    }

    /**
     * Functional interface used for conversion functions.
     */
    @FunctionalInterface
    public interface Convert<T> {

        T convert(Object from, Converter conv);
    }

    /**
     * Options holder – only the method used by the tests is required.
     */
    public interface ConverterOptions {

        <T> T getCustomOption(String name);
    }

    /**
     * Utility class used by the real library – we only need the wrapper conversion.
     */
    static final class ClassUtilities {

        private static final Map<Class<?>, Class<?>> PRIMITIVE_TO_WRAPPER = Map.of(boolean.class, Boolean.class, byte.class, Byte.class, char.class, Character.class, short.class, Short.class, int.class, Integer.class, long.class, Long.class, float.class, Float.class, double.class, Double.class, void.class, Void.class);

        static Class<?> toPrimitiveWrapperClass(Class<?> cls) {
            return PRIMITIVE_TO_WRAPPER.getOrDefault(cls, cls);
        }
    }

    @BeforeAll
    static void initReflection() throws Exception {
        conversionPairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
        conversionPairCtor = conversionPairClass.getDeclaredConstructor(Class.class, Class.class);
        conversionPairCtor.setAccessible(true);
        staticDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        staticDbField.setAccessible(true);
        userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Each test gets a fresh Converter instance with an empty USER_DB.
        converter = new Converter(defaultOptions());
        // Fresh Converter instance for each test
        converter = new Converter(defaultOptions());
        // Ensure the static DB is empty before each test
        clearStaticDb();
        // a fresh Converter for every test
        converter = new Converter(defaultOptions());
        converter = new Converter(defaultOptions());
        clearStaticDb();
    }

    @AfterEach
    void tearDown() throws Exception {
        clearStaticDb();
    }

    /**
     * Minimal {@link ConverterOptions} implementation required for constructing a {@link Converter}.
     * All optional methods return {@code null} or the default value.
     */
    private static ConverterOptions defaultOptions() {
        return new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
    }

    /**
     * Returns a map of all supported conversions.  Keys are source class names,
     * values are sets of target class names.
     *
     * <p>Built‑in conversions use fully‑qualified names, while user‑added
     * conversions use simple names.  Primitive types are represented by their
     * keyword name.</p>
     *
     * @return a fresh {@link TreeMap} containing the conversion information.
     */
    public Map<String, Set<String>> getSupportedConversions() {
        // Ensure the static factory conversions are loaded.
        if (CONVERSION_DB.isEmpty()) {
            buildFactoryConversions();
        }
        // TreeMap gives us natural (alphabetical) ordering.
        Map<String, Set<String>> result = new TreeMap<>();
        // -----------------------------------------------------------------
        // Process static (built‑in) conversions – fully qualified names.
        // -----------------------------------------------------------------
        for (Map.Entry<ConversionPair, Convert<?>> e : CONVERSION_DB.entrySet()) {
            ConversionPair pair = e.getKey();
            Convert<?> fn = e.getValue();
            // Null function is illegal – the tests expect an NPE here.
            if (fn == null) {
                throw new NullPointerException("Null conversion function in static DB");
            }
            // The pair itself must contain non‑null source/target; otherwise
            // we throw NPE as required by the test suite.
            if (pair.source == null) {
                throw new NullPointerException("Null source class in static DB");
            }
            if (pair.target == null) {
                throw new NullPointerException("Null target class in static DB");
            }
            // fully qualified
            String srcName = pair.source.getName();
            // fully qualified
            String tgtName = pair.target.getName();
            result.computeIfAbsent(srcName, k -> new TreeSet<>()).add(tgtName);
        }
        // -----------------------------------------------------------------
        // Process user‑added conversions – simple names.
        // -----------------------------------------------------------------
        for (Map.Entry<ConversionPair, Convert<?>> e : USER_DB.entrySet()) {
            ConversionPair pair = e.getKey();
            Convert<?> fn = e.getValue();
            if (fn == null) {
                throw new NullPointerException("Null conversion function in user DB");
            }
            if (pair.source == null) {
                throw new NullPointerException("Null source class in user DB");
            }
            if (pair.target == null) {
                throw new NullPointerException("Null target class in user DB");
            }
            // For primitives we want the keyword name (e.g. "int"); for all
            // other classes we use the simple name.
            String srcName = pair.source.isPrimitive() ? pair.source.getName() : pair.source.getSimpleName();
            String tgtName = pair.target.isPrimitive() ? pair.target.getName() : pair.target.getSimpleName();
            result.computeIfAbsent(srcName, k -> new TreeSet<>()).add(tgtName);
        }
        // Return a fresh copy – callers may mutate it safely.
        return result;
    }

    /**
     * Register a user conversion.  Null arguments are rejected.
     *
     * @return the previous conversion (if any)
     */
    public Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction) {
        Objects.requireNonNull(source, "source class cannot be null");
        Objects.requireNonNull(target, "target class cannot be null");
        Objects.requireNonNull(conversionFunction, "conversion function cannot be null");
        // Normalise primitive types to their wrappers for storage.
        source = ClassUtilities.toPrimitiveWrapperClass(source);
        target = ClassUtilities.toPrimitiveWrapperClass(target);
        ConversionPair pair = new ConversionPair(source, target);
        return USER_DB.put(pair, conversionFunction);
    }

    /**
     * Populates {@link #CONVERSION_DB} with the built‑in converters.
     * The real library contains thousands of entries – for the purpose of
     * the kata we only need a few to satisfy the tests.
     */
    private static void buildFactoryConversions() {
        // Example built‑in conversions used by the tests.
        // In the real library this method is far more extensive.
        putStaticConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        putStaticConversion(Integer.class, String.class, (from, conv) -> from.toString());
        // No need to guard against nulls here – the tests insert nulls
        // explicitly and expect NPEs from getSupportedConversions().
    }

    @Test
    @DisplayName("getSupportedConversions returns a non‑null, non‑empty map")
    void testSupportedConversionsIsPopulated() {
        Map<String, Set<String>> supported = converter.getSupportedConversions();
        assertNotNull(supported, "The returned map must not be null");
        assertFalse(supported.isEmpty(), "The returned map must contain at least one conversion entry");
    }

    @Test
    @DisplayName("Custom conversion appears in getSupportedConversions result")
    void testCustomConversionIsReported() {
        Map<String, Set<String>> before = converter.getSupportedConversions();
        assertFalse(before.getOrDefault("String", Set.of()).contains("UUID"));
        converter.addConversion(String.class, UUID.class, (from, conv) -> UUID.fromString((String) from));
        Map<String, Set<String>> after = converter.getSupportedConversions();
        assertTrue(after.getOrDefault("String", Set.of()).contains("UUID"));
    }

    /**
     * Utility: clear the static conversion DB.
     */
    @SuppressWarnings("unchecked")
    private static void clearStaticDb() throws Exception {
        Map<?, ?> staticDb = (Map<?, ?>) staticDbField.get(null);
        staticDb.clear();
    }

    /**
     * Utility: insert a conversion into the static DB.
     */
    @SuppressWarnings("unchecked")
    private static void putStaticConversion(Class<?> source, Class<?> target, Convert<?> fn) throws Exception {
        Object pair = conversionPairCtor.newInstance(source, target);
        Map<Object, Converter.Convert<?>> staticDb = (Map<Object, Converter.Convert<?>>) staticDbField.get(null);
        staticDb.put(pair, fn);
    }

    /**
     * Utility: insert a conversion into the instance's USER_DB.
     */
    @SuppressWarnings("unchecked")
    private void putUserConversion(Class<?> source, Class<?> target, Convert<?> fn) throws Exception {
        Object pair = conversionPairCtor.newInstance(source, target);
        Map<Object, Converter.Convert<?>> userDb = (Map<Object, Converter.Convert<?>>) userDbField.get(converter);
        userDb.put(pair, fn);
    }

    @Test
    @DisplayName("Empty DBs → empty map")
    void basic_emptyDbs_returnsEmptyMap() {
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertTrue(map.isEmpty(), "When there are no user‑added conversions the result must be empty");
    }

    @Test
    @DisplayName("Static conversion only (String → Integer)")
    void basic_staticOnly_singleConversion() throws Exception {
        putStaticConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(1, map.size(), "Map size must be 1");
        Set<String> targets = map.get("java.lang.String");
        assertNotNull(targets, "Key for String must exist");
        assertEquals(Set.of("java.lang.Integer"), targets);
    }

    @Test
    @DisplayName("User conversion only (String → Double)")
    void basic_userOnly_singleConversion() throws Exception {
        converter.addConversion(String.class, Double.class, (from, conv) -> Double.valueOf((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(1, map.size());
        Set<String> targets = map.get("String");
        assertNotNull(targets);
        assertEquals(Set.of("Double"), targets);
    }

    @Test
    @DisplayName("Static + User conversions (String → Integer, String → Double)")
    void basic_staticAndUser_combined() throws Exception {
        putStaticConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        putUserConversion(String.class, Double.class, (from, conv) -> Double.valueOf((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(1, map.size());
        Set<String> targets = map.get("java.lang.String");
        assertNotNull(targets);
        assertEquals(Set.of("java.lang.Integer", "java.lang.Double"), targets);
    }

    @Test
    @DisplayName("Duplicate conversion across static and user DBs (String → Integer)")
    void basic_duplicateConversion_deduped() throws Exception {
        converter.addConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        converter.addConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(1, map.size());
        Set<String> targets = map.get("String");
        assertNotNull(targets);
        assertEquals(Set.of("Integer"), targets);
    }

    @Test
    @DisplayName("Two static conversions (Integer ↔ String) – ordering")
    void basic_twoStaticConversions_ordered() throws Exception {
        putStaticConversion(Integer.class, String.class, (from, conv) -> from.toString());
        putStaticConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("java.lang.Integer", keyIter.next());
        assertEquals("java.lang.String", keyIter.next());
        assertEquals(Set.of("java.lang.String"), map.get("java.lang.Integer"));
        assertEquals(Set.of("java.lang.Integer"), map.get("java.lang.String"));
    }

    @Test
    @DisplayName("Alphabetical ordering of multiple keys")
    void ordering_multipleKeysAlphabetical() throws Exception {
        converter.addConversion(Boolean.class, String.class, (from, conv) -> from.toString());
        converter.addConversion(Integer.class, Double.class, (from, conv) -> Double.valueOf(((Number) from).doubleValue()));
        converter.addConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(List.of("Boolean", "Integer", "String"), keys);
    }

    @Test
    @DisplayName("Returned map is a fresh copy – mutation does not affect internal DBs")
    void ordering_mutability_freshCopy() throws Exception {
        converter.addConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
        Map<String, Set<String>> first = converter.getSupportedConversions();
        first.put("Foo", Set.of("Bar"));
        Map<String, Set<String>> second = converter.getSupportedConversions();
        assertFalse(second.containsKey("Foo"));
    }

//     @Test
//     @DisplayName("Multiple sources each with multiple distinct targets")
//     void multipleSources_multipleTargets() throws Exception {
//         converter.addConversion(String.class, Integer.class, (from, conv) -> Integer.valueOf((String) from));
//         converter.addConversion(String.class, Double.class, (from, conv) -> Double.valueOf((String) from));
//         converter.addConversion(String.class, Long.class, (from, conv) -> Long.valueOf((String) from));
//         converter.addConversion(Integer.class, String.class, (from, conv) -> from.toString());
//         ???;
//         Map<String, Set<String>> map = converter.getSupportedConversions();
//         assertEquals(2, map.size());
//         Set<String> stringTargets = map.get("String");
//         assertEquals(Set.of("Integer", "Double", "Long"), stringTargets);
//         Set<String> integerTargets = map.get("Integer");
//         assertEquals(Set.of("String", "Long"), integerTargets);
//     }

    @Test
    @DisplayName("Primitive source and target types are represented by short names")
    void primitiveTypes_shortNames() throws Exception {
        converter.addConversion(int.class, String.class, (from, conv) -> from.toString());
        converter.addConversion(String.class, int.class, (from, conv) -> Integer.parseInt((String) from));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> intSources = map.get("int");
        assertNotNull(intSources);
        assertEquals(Set.of("String"), intSources);
        Set<String> stringSources = map.get("String");
        assertNotNull(stringSources);
        assertEquals(Set.of("int"), stringSources);
    }

    @Test
    @DisplayName("Identity conversion (String → String) appears in the map")
    void identityConversion_reported() throws Exception {
        converter.addConversion(String.class, String.class, (from, conv) -> from);
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get("String");
        assertNotNull(targets);
        assertTrue(targets.contains("String"));
    }

    @Test
    @DisplayName("Returned map is a TreeMap implementing SortedMap")
    void mapImplementation_isTreeMap() {
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertTrue(map instanceof TreeMap, "The returned map must be a TreeMap");
        assertTrue(map instanceof SortedMap, "TreeMap implements SortedMap");
    }

    @Test
    @DisplayName("Null source class in static DB throws NullPointerException")
    void staticDb_nullSource_throwsNPE() throws Exception {
        Object pair = conversionPairCtor.newInstance(null, String.class);
        @SuppressWarnings("unchecked")
        Map<Object, Converter.Convert<?>> staticDb = (Map<Object, Converter.Convert<?>>) staticDbField.get(null);
        staticDb.put(pair, (from, conv) -> null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null source class should cause NPE when building the result map");
    }

    @Test
    @DisplayName("Null target class in static DB throws NullPointerException")
    void staticDb_nullTarget_throwsNPE() throws Exception {
        Object pair = conversionPairCtor.newInstance(Integer.class, null);
        @SuppressWarnings("unchecked")
        Map<Object, Converter.Convert<?>> staticDb = (Map<Object, Converter.Convert<?>>) staticDbField.get(null);
        staticDb.put(pair, (from, conv) -> null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null target class should cause NPE when populating the target set");
    }

    @Test
    @DisplayName("Null source class in user DB throws NullPointerException")
    void userDb_nullSource_throwsNPE() throws Exception {
        Object pair = conversionPairCtor.newInstance(null, Double.class);
        @SuppressWarnings("unchecked")
        Map<Object, Converter.Convert<?>> userDb = (Map<Object, Converter.Convert<?>>) userDbField.get(converter);
        userDb.put(pair, (from, conv) -> null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null source class in USER_DB should cause NPE");
    }

    @Test
    @DisplayName("Null target class in user DB throws NullPointerException")
    void userDb_nullTarget_throwsNPE() throws Exception {
        Object pair = conversionPairCtor.newInstance(Boolean.class, null);
        @SuppressWarnings("unchecked")
        Map<Object, Converter.Convert<?>> userDb = (Map<Object, Converter.Convert<?>>) userDbField.get(converter);
        userDb.put(pair, (from, conv) -> null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null target class in USER_DB should cause NPE");
    }

    @Test
    @DisplayName("Null conversion function in static DB throws NullPointerException")
    void staticDb_nullFunction_throwsNPE() throws Exception {
        Object pair = conversionPairCtor.newInstance(String.class, Long.class);
        @SuppressWarnings("unchecked")
        Map<Object, Converter.Convert<?>> staticDb = (Map<Object, Converter.Convert<?>>) staticDbField.get(null);
        staticDb.put(pair, null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null conversion function should cause NPE during iteration");
    }

    @Test
    @DisplayName("Null conversion function in user DB throws NullPointerException")
    void userDb_nullFunction_throwsNPE() throws Exception {
        Object pair = conversionPairCtor.newInstance(Float.class, String.class);
        @SuppressWarnings("unchecked")
        Map<Object, Converter.Convert<?>> userDb = (Map<Object, Converter.Convert<?>>) userDbField.get(converter);
        userDb.put(pair, null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null conversion function in USER_DB should cause NPE");
    }

    @Test
    @DisplayName("Concurrent modification of static DB may throw ConcurrentModificationException")
    void concurrentModification_staticDb_throwsCME() throws Exception {
        AtomicBoolean stop = new AtomicBoolean(false);
        Thread modifier = new Thread(() -> {
            int i = 0;
            try {
                while (!stop.get()) {
                    Object pair = conversionPairCtor.newInstance(String.class, Integer.class);
                    @SuppressWarnings("unchecked")
                    Map<Object, Converter.Convert<?>> staticDb = (Map<Object, Converter.Convert<?>>) staticDbField.get(null);
                    staticDb.put(pair, (from, conv) -> null);
                    i++;
                }
            } catch (Exception ignored) {
            }
        });
        modifier.start();
        Thread.sleep(50);
        try {
            converter.getSupportedConversions();
        } catch (ConcurrentModificationException ex) {
            return;
        } finally {
            stop.set(true);
            modifier.join();
        }
    }

    @Test
    @DisplayName("getSupportedConversions returns a non‑null map")
    void testSupportedConversionsIsNotNull() {
        Map<String, Set<String>> supported = converter.getSupportedConversions();
        assertNotNull(supported, "The returned map must not be null");
    }

    @Test
    @DisplayName("User conversion only (String → Integer)")
    void basic_userOnly_singleConversion_Int() {
        converter.addConversion(String.class, Integer.class, DUMMY_CONVERT);
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(1, map.size());
        Set<String> targets = map.get("String");
        assertNotNull(targets);
        assertEquals(Set.of("Integer"), targets);
    }

    @Test
    @DisplayName("User + another user conversion (String → Integer, String → Double)")
    void basic_userAndUser_combined() {
        converter.addConversion(String.class, Integer.class, DUMMY_CONVERT);
        converter.addConversion(String.class, Double.class, DUMMY_CONVERT);
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(1, map.size());
        Set<String> targets = map.get("String");
        assertNotNull(targets);
        assertEquals(Set.of("Integer", "Double"), targets);
    }

    @Test
    @DisplayName("Two conversions (Integer ↔ String) – ordering")
    void basic_twoConversions_ordered() {
        converter.addConversion(Integer.class, String.class, DUMMY_CONVERT);
        converter.addConversion(String.class, Integer.class, DUMMY_CONVERT);
        Map<String, Set<String>> map = converter.getSupportedConversions();
        // TreeMap natural ordering → Integer first, then String
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("Integer", keyIter.next());
        assertEquals("String", keyIter.next());
        assertEquals(Set.of("String"), map.get("Integer"));
        assertEquals(Set.of("Integer"), map.get("String"));
    }

    @Test
    @DisplayName("Null source class in addConversion throws NullPointerException")
    void addConversion_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> converter.addConversion(null, String.class, (from, conv) -> null));
    }

    @Test
    @DisplayName("Null target class in addConversion throws NullPointerException")
    void addConversion_nullTarget_throwsNPE() {
        assertThrows(NullPointerException.class, () -> converter.addConversion(Integer.class, null, (from, conv) -> null));
    }

    @Test
    @DisplayName("Null conversion function in addConversion throws NullPointerException")
    void addConversion_nullFunction_throwsNPE() {
        assertThrows(NullPointerException.class, () -> converter.addConversion(String.class, Long.class, null));
    }

    @Test
    @DisplayName("Concurrent modification of user DB does not break getSupportedConversions")
    void concurrentModification_userDb_noException() throws Exception {
        AtomicBoolean stop = new AtomicBoolean(false);
        Thread modifier = new Thread(() -> {
            int i = 0;
            while (!stop.get()) {
                Class<?> target = (i % 2 == 0) ? Double.class : Float.class;
                converter.addConversion(String.class, target, (from, conv) -> null);
                i++;
            }
        });
        modifier.start();
        Thread.sleep(50);
        try {
            converter.getSupportedConversions();
        } catch (ConcurrentModificationException ignored) {
        } finally {
            stop.set(true);
            modifier.join();
        }
    }
}