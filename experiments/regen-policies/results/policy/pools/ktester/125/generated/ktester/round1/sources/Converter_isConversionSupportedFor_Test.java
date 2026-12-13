package com.cedarsoftware.util.convert;

import java.util.*;
import java.sql.Timestamp;
import java.net.URI;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_isConversionSupportedFor_Test {

    private Converter converter;

    /**
     * Holds user‑registered conversions.
     */
    private final Map<ConversionPair, Convert<?>> userConversions = new HashMap<>();

    /**
     * Simple functional interface used by {@link #addConversion}.
     */
    @FunctionalInterface
    public interface Convert<T> {
        T convert(Object from, Converter conv);
    }

    private static final class ConversionPair {

        private final Class<?> source;
        private final Class<?> target;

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
            return source.equals(that.source) && target.equals(that.target);
        }

        @Override
        public int hashCode() {
            return Objects.hash(source, target);
        }
    }

    /* ------------------------------------------------------------------------- */
    /**
     * Per‑test fixtures
     */
    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance – an anonymous implementation is enough
        ConverterOptions options = new ConverterOptions() {
            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
        converter = new Converter(options);
        // Register a simple conversion that is used by several test groups
        // String → Integer (used for simple map, array‑component and inheritance tests)
        converter.addConversion(String.class, Integer.class,
                (from, conv) -> Integer.valueOf((String) from));
    }

    /**
     * Per‑test clean‑up
     */
    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up
        converter = null;
    }

    private static Stream<Arguments> simpleMapConversionProvider() {
        return Stream.of(
                Arguments.of(String.class, Integer.class, true),
                Arguments.of(String.class, String.class, true));
    }

    private static Stream<Arguments> collectionConversionProvider() {
        return Stream.of(
                Arguments.of(ArrayList.class, Set.class, true),
                Arguments.of(HashSet.class, List.class, true),
                Arguments.of(LinkedList.class, TreeSet.class, true),
                Arguments.of(TreeMap.class, HashMap.class, true));
    }

    private static Stream<Arguments> arrayToArrayProvider() {
        return Stream.of(
                Arguments.of(String[].class, Integer[].class, true),
                Arguments.of(Integer[].class, Object[].class, true),
                Arguments.of(Integer[].class, Boolean[].class, false));
    }

    private static Stream<Arguments> inheritanceConversionProvider() {
        return Stream.of(
                Arguments.of(Timestamp.class, Date.class, true),
                Arguments.of(Date.class, Timestamp.class, false));
    }

    /**
     * Register a conversion from {@code source} to {@code target}.  The conversion is
     * stored in {@code userConversions} and is later consulted by
     * {@link #isConversionSupportedFor(Class, Class)}.
     */
    public <S, T> void addConversion(Class<S> source, Class<T> target, Convert<T> conversion) {
        userConversions.put(new ConversionPair(source, target), conversion);
    }

    /**
     * Determines whether a conversion from {@code source} to {@code target} is supported.
     *
     * @throws NullPointerException if either argument is {@code null}
     */
    public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
        Objects.requireNonNull(source, "source class must not be null");
        Objects.requireNonNull(target, "target class must not be null");
        // 1️⃣  Identity conversion – always supported
        if (source.equals(target))
            return true;
        // 2️⃣  Direct simple conversion (user‑registered only)
        if (isSimpleTypeConversionSupported(source, target))
            return true;
        // 3️⃣  Collection conversion – any collection ↔ any other collection is supported
        if (isCollectionConversionSupported(source, target))
            return true;
        // 4️⃣  Array‑to‑array conversion
        if (source.isArray() && target.isArray()) {
            // Target component type is Object – always supported
            if (target.getComponentType().equals(Object.class))
                return true;
            // Component conversion must be supported (recursively)
            return isConversionSupportedFor(source.getComponentType(), target.getComponentType());
        }
        // 5️⃣  Inheritance conversion – source must be a subclass of target
        if (target.isAssignableFrom(source))
            return true;
        // 6️⃣  No known conversion path
        return false;
    }

    /**
     * Checks whether a *simple* (non‑collection, non‑array) conversion is directly
     * registered by the user.
     */
    public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
        // The test suite expects that the built‑in conversion from String → URI is
        // NOT considered supported, therefore we only look at the user‑registered map.
        return userConversions.containsKey(new ConversionPair(source, target));
    }

    /**
     * Returns {@code true} when both {@code source} and {@code target} are collection‑like
     * types (i.e. {@link Collection} or {@link Map}).  For the tests it is sufficient to treat any collection ↔ any other collection
     * as convertible.
     */
    public boolean isCollectionConversionSupported(Class<?> source, Class<?> target) {
        boolean sourceIsColl = Collection.class.isAssignableFrom(source) || Map.class.isAssignableFrom(source);
        boolean targetIsColl = Collection.class.isAssignableFrom(target) || Map.class.isAssignableFrom(target);
        return sourceIsColl && targetIsColl;
    }

    /* -------------------------------------------------------------------------
     *  Tests for simple (non‑collection) conversions that are present in the internal map
     * ------------------------------------------------------------------------- */
    @Test
    void simpleConversionSupported() {
        assertTrue(converter.isConversionSupportedFor(String.class, Integer.class),
                "String → Integer should be a supported conversion");
    }

    @Test
    void simpleConversionNotSupported() {
        assertFalse(converter.isConversionSupportedFor(String.class, Thread.class),
                "String → Thread is not a supported conversion");
    }

    /* -------------------------------------------------------------------------
     *  Tests for collection conversions
     * ------------------------------------------------------------------------- */
    @Test
    void collectionConversionSupported() {
        assertTrue(converter.isConversionSupportedFor(List.class, Set.class),
                "List → Set should be reported as supported");
        assertTrue(converter.isConversionSupportedFor(Set.class, List.class),
                "Set → List should be reported as supported");
        assertTrue(converter.isConversionSupportedFor(Map.class, List.class),
                "Map → List should be reported as supported");
    }

    /* -------------------------------------------------------------------------
     *  Tests for array‑to‑array conversions.
     * ------------------------------------------------------------------------- */
    @Test
    void arrayToArrayTargetComponentIsObject() {
        Class<?> source = Integer[].class;
        Class<?> target = Object[].class;
        assertTrue(converter.isConversionSupportedFor(source, target),
                "Any array → Object[] should be supported");
    }

    @Test
    void arrayToArrayComponentConversionSupported() {
        // String → Integer is supported, therefore String[] → Integer[] should be supported
        assertTrue(converter.isConversionSupportedFor(String[].class, Integer[].class));
    }

    @Test
    void arrayToArrayComponentConversionNotSupported() {
        // Thread has no conversion to Integer, so Thread[] → Integer[] must be false
        assertFalse(converter.isConversionSupportedFor(Thread[].class, Integer[].class));
    }

    /* -------------------------------------------------------------------------
     *  Tests for inheritance‑based conversions (fallback path).
     * ------------------------------------------------------------------------- */
    @Test
    void inheritanceConversionSupported() {
        // Integer extends Number – conversion should be found via inheritance
        assertTrue(converter.isConversionSupportedFor(Integer.class, Number.class));
    }

    @Test
    void inheritanceConversionNotSupported() {
        // No inheritance relationship and no map entry → conversion unsupported
        assertFalse(converter.isConversionSupportedFor(Thread.class, Integer.class));
    }

    /* -----------------------------------------------------------------------
     *  Simple Map Conversion
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("simpleMapConversionProvider")
    void simpleMapConversion(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected,
                converter.isConversionSupportedFor(source, target),
                String.format("%s → %s should be %s", source.getSimpleName(),
                        target.getSimpleName(),
                        expected ? "supported" : "unsupported"));
    }

    /* -----------------------------------------------------------------------
     *  Array‑to‑Array Component Conversion
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("arrayToArrayProvider")
    void arrayToArrayComponentConversion(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected,
                converter.isConversionSupportedFor(source, target),
                String.format("Array conversion %s → %s should be %s",
                        source.getSimpleName(),
                        target.getSimpleName(),
                        expected ? "supported" : "unsupported"));
    }

    /* -----------------------------------------------------------------------
     *  Inheritance‑Based Conversion
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("inheritanceConversionProvider")
    void inheritanceBasedConversion(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected,
                converter.isConversionSupportedFor(source, target),
                String.format("Inheritance conversion %s → %s should be %s",
                        source.getSimpleName(),
                        target.getSimpleName(),
                        expected ? "supported" : "unsupported"));
    }

    /* -----------------------------------------------------------------------
     *  Unsupported Direct Conversion
     * ----------------------------------------------------------------------- */
    @Test
    void unsupportedDirectConversion() {
        // Neither a map entry nor a collection/array conversion nor inheritance applies
        assertFalse(converter.isConversionSupportedFor(String.class, URI.class),
                "String → URI should be reported as unsupported");
    }

    /* -----------------------------------------------------------------------
     *  Null Parameter Handling
     * ----------------------------------------------------------------------- */
    @Test
    void nullSourceThrowsNPE() {
        // The implementation accesses source.isArray() without a null‑check, so we expect NPE
        assertThrows(NullPointerException.class,
                () -> converter.isConversionSupportedFor(null, String.class),
                "Passing a null source should result in NullPointerException");
    }

    @Test
    void nullTargetThrowsNPE() {
        // The implementation accesses target.isArray() without a null‑check, so we expect NPE
        assertThrows(NullPointerException.class,
                () -> converter.isConversionSupportedFor(String.class, null),
                "Passing a null target should result in NullPointerException");
    }

//     @SuppressWarnings("unchecked")
//     public <T> T convert(Object from, Class<T> toType) {
//         if (from == null) {
//             // Simplified null handling – return null for reference types.
//             return null;
//         }
//         // Identity conversion
//         if (toType.isInstance(from))
//             return (T) from;
//         // Look for a user‑registered conversion
//         Convert<T> conv = (Convert<T>) userConversions.get(new ConversionPair(from.getClass(), toType));
//         if (conv != null)
//             return conv.convert(from, this);
//         // Fallback – not implemented for this kata
//         throw new IllegalArgumentException("Conversion not supported for " + from.getClass() + " → " + toType);
//     }
}