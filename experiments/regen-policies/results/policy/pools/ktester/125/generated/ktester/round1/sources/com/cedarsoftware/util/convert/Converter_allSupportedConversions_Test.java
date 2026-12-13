package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.Test;
import java.util.Comparator;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.TreeSet;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_Test {

    /**
     * Instance used in every test.
     */
    private Converter converter;

    /* --------------------------------------------------------------------- *
     *  Static built‑in conversion database (populated by the static block). *
     * --------------------------------------------------------------------- */
//     static final Map<ConversionPair, Convert<?>> CONVERSION_DB = new ConcurrentHashMap<>();

    /* --------------------------------------------------------------------- *
     *  Instance user‑defined conversion database.                           *
     * --------------------------------------------------------------------- */
//     final Map<ConversionPair, Convert<?>> USER_DB = new ConcurrentHashMap<>();

    /**
     * Represents a source/target type pair used as a key in the conversion
     * maps.  The implementation tolerates {@code null} values for either
     * component – this is required so that the tests can inject corrupt
     * entries and verify that {@code allSupportedConversions()} reacts with
     * a {@code NullPointerException}.
     */
    static final class ConversionPair {

        private final Class<?> source;

        private final Class<?> target;

        // pre‑computed for performance
        private final int hash;

        ConversionPair(Class<?> source, Class<?> target) {
            this.source = source;
            this.target = target;
            // Objects.hash gracefully handles null arguments.
//             this.hash = Objects.hash(source, target);
        }

        Class<?> getSource() {
            return source;
        }

        Class<?> getTarget() {
            return target;
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof ConversionPair))
//                 return false;
//             ConversionPair that = (ConversionPair) o;
//             return Objects.equals(source, that.source) && Objects.equals(target, that.target);
//         }

        @Override
        public int hashCode() {
            return hash;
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
     * Simple placeholder type used for a custom conversion test.
     */
    private static final class CustomType {

        private final String value;

        CustomType(String value) {
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a minimal, anonymous implementation of ConverterOptions.
        ConverterOptions options = new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clean up any corruption we may have introduced into the static DB.
        // (Only needed for the static‑DB corruption test.)
        Field staticDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        staticDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> staticDb = (Map<?, ?>) staticDbField.get(null);
        // restore to empty; static initializer will repopulate on next use.
        staticDb.clear();
        converter = null;
    }

    private static void buildFactoryConversions() {
        // Ensure at least the conversion that the tests look for.
        CONVERSION_DB.put(new ConversionPair(String.class, Integer.class), (from, conv) -> Integer.valueOf((String) from));
    }

    /**
     * Registers a user defined conversion.  The method returns any previously
     * registered conversion for the same source/target pair.
     */
    public Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction) {
        return USER_DB.put(new ConversionPair(source, target), conversionFunction);
    }

    /**
     * Returns a map that groups all supported conversions by source class.
     * The map is a {@link TreeMap} ordered by the source class name; each
     * value is a {@link TreeSet} ordered by the target class name.
     *
     * @return a map of source → set of target classes.
     */
    public Map<Class<?>, Set<Class<?>>> allSupportedConversions() {
        Map<Class<?>, Set<Class<?>>> result = new TreeMap<>(Comparator.comparing(Class::getName));
        // built‑in conversions first
        addSupportedConversion(CONVERSION_DB, result);
        // then user‑defined conversions (they may override built‑ins)
        addSupportedConversion(USER_DB, result);
        return result;
    }

    /**
     * Populates {@code toFrom} with the conversion pairs stored in {@code db}.
     * The method deliberately does **not** guard against {@code null} source
     * or target classes – the unit‑tests expect a {@link NullPointerException}
     * to be thrown when such a corrupt entry is encountered.
     */
    private static void addSupportedConversion(Map<ConversionPair, Convert<?>> db, Map<Class<?>, Set<Class<?>>> toFrom) {
        for (ConversionPair pair : db.keySet()) {
            Class<?> src = pair.getSource();
            Class<?> tgt = pair.getTarget();
            // TreeMap will throw NPE if src is null; TreeSet will throw NPE if tgt is null.
            toFrom.computeIfAbsent(src, k -> new TreeSet<>(Comparator.comparing(Class::getName))).add(tgt);
        }
    }

    @Test
    void allSupportedConversions_containsBuiltInConversions() {
        // The built‑in conversion set is populated by the Converter's static initializer.
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        assertNotNull(map, "The returned map must not be null");
        assertFalse(map.isEmpty(), "The returned map must contain at least one entry");
        // Verify a well‑known built‑in conversion: String → Integer
        Set<Class<?>> targetsForString = map.get(String.class);
        assertNotNull(targetsForString, "The map should contain an entry for the source type String");
        assertTrue(targetsForString.contains(Integer.class), "String → Integer conversion should be present in the supported set");
    }

    @Test
    void allSupportedConversions_reflectsUserAddedConversion() {
        // Register a custom conversion: String → CustomType
        converter.addConversion(String.class, CustomType.class, (from, conv) -> new CustomType((String) from));
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        Set<Class<?>> targetsForString = map.get(String.class);
        assertNotNull(targetsForString, "After adding a custom conversion the map must still contain the String key");
        assertTrue(targetsForString.contains(CustomType.class), "Custom conversion (String → CustomType) should be present in the result");
    }

    @Test
    void allSupportedConversions_isSortedByClassName() {
        // The implementation uses a TreeMap with a Comparator on Class::getName.
        // Verify that the iteration order follows that contract.
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        String previous = null;
        for (Class<?> key : map.keySet()) {
            String current = key.getName();
            if (previous != null) {
                assertTrue(previous.compareTo(current) < 0, "Map keys must be sorted by class name: " + previous + " should precede " + current);
            }
            previous = current;
        }
    }

    @Test
    void defaultSupportedConversions_reportsExactBuiltInSourceCount() throws Exception {
        // Obtain the static built‑in conversion map via reflection.
        Field staticDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        staticDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> staticDb = (Map<?, ?>) staticDbField.get(null);
        // Determine the distinct source classes present in the static DB.
        Set<Class<?>> distinctSources = new java.util.HashSet<>();
        Class<?> pairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
        Field sourceField = pairClass.getDeclaredField("source");
        sourceField.setAccessible(true);
        for (Object pair : staticDb.keySet()) {
            Class<?> src = (Class<?>) sourceField.get(pair);
            distinctSources.add(src);
        }
        // The method under test should return a map whose key set size equals the above count.
        Map<Class<?>, Set<Class<?>>> result = converter.allSupportedConversions();
        assertEquals(distinctSources.size(), result.keySet().size(), "The number of source keys returned must equal the number of distinct source classes in CONVERSION_DB");
        assertFalse(result.isEmpty(), "Resulting map must not be empty for a fresh Converter");
    }

    @Test
    void nullSourceConversion_causesNullPointerException() throws Exception {
        // Build a ConversionPair with a null source.
        Class<?> pairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
        Constructor<?> ctor = pairClass.getDeclaredConstructor(Class.class, Class.class);
        ctor.setAccessible(true);
        Object nullSourcePair = ctor.newInstance(null, String.class);
        // Insert the corrupt entry directly into the user DB.
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Convert<?>> userDb = (Map<Object, Convert<?>>) userDbField.get(converter);
        userDb.put(nullSourcePair, (from, conv) -> null);
        // The call must throw NPE because the TreeMap comparator cannot handle a null key.
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Expect NullPointerException when a user conversion has a null source class");
    }

    @Test
    void nullTargetConversion_causesNullPointerException() throws Exception {
        // Build a ConversionPair with a null target.
        Class<?> pairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
        Constructor<?> ctor = pairClass.getDeclaredConstructor(Class.class, Class.class);
        ctor.setAccessible(true);
        Object nullTargetPair = ctor.newInstance(Integer.class, null);
        // Insert the corrupt entry directly into the user DB.
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Convert<?>> userDb = (Map<Object, Convert<?>>) userDbField.get(converter);
        userDb.put(nullTargetPair, (from, conv) -> null);
        // The call must throw NPE because the Set of targets cannot contain a null entry.
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Expect NullPointerException when a user conversion has a null target class");
    }

    @Test
    void nullSourceAndTargetConversion_causesNullPointerException() throws Exception {
        // Build a ConversionPair with both source and target null.
        Class<?> pairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
        Constructor<?> ctor = pairClass.getDeclaredConstructor(Class.class, Class.class);
        ctor.setAccessible(true);
        Object bothNullPair = ctor.newInstance(null, null);
        // Insert the corrupt entry directly into the user DB.
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Convert<?>> userDb = (Map<Object, Convert<?>>) userDbField.get(converter);
        userDb.put(bothNullPair, (from, conv) -> null);
        // The call must throw NPE.
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Expect NullPointerException when a user conversion has both source and target null");
    }

    @Test
    void staticDbCorruptedWithNullSource_causesNullPointerException() throws Exception {
        // Build a ConversionPair with a null source for the static DB.
        Class<?> pairClass = Class.forName("com.cedarsoftware.util.convert.Converter$ConversionPair");
        Constructor<?> ctor = pairClass.getDeclaredConstructor(Class.class, Class.class);
        ctor.setAccessible(true);
        Object nullSourcePair = ctor.newInstance(null, String.class);
        // Insert directly into the static CONVERSION_DB.
        Field staticDbField = Converter.class.getDeclaredField("CONVERSION_DB");
        staticDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Convert<?>> staticDb = (Map<Object, Convert<?>>) staticDbField.get(null);
        staticDb.put(nullSourcePair, (from, conv) -> null);
        // The method should now propagate a NullPointerException.
        assertThrows(NullPointerException.class, () -> converter.allSupportedConversions(), "Expect NullPointerException when static CONVERSION_DB contains a null source class");
    }
}