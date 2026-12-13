package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Month;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert_Test {

    private Converter converter;

    /**
     * Key used by the test suite for map‑to‑value conversions.
     */
    public static final String VALUE = "_v";

    /**
     * User supplied conversions – they take precedence over the built‑in ones.
     */
    private final Map<ConversionPair, Convert<?, ?>> userConversions = new HashMap<>();

    /**
     * Options are not used by the tests but are kept for API compatibility.
     */
    private final ConverterOptions options;

    /**
     * Simple holder for a conversion function.
     */
    @FunctionalInterface
    public interface Convert<S, T> {
        T apply(S from, Converter converter);
    }

    /**
     * Pair of source/target classes used as a map key for custom conversions.
     */
    private static final class ConversionPair {
        private final Class<?> source;
        private final Class<?> target;

        ConversionPair(Class<?> source, Class<?> target) {
            this.source = source;
            this.target = target;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ConversionPair)) return false;
            ConversionPair that = (ConversionPair) o;
            return source.equals(that.source) && target.equals(that.target);
        }

        @Override
        public int hashCode() {
            return Objects.hash(source, target);
        }
    }

    /**
     * Create a fresh {@link Converter} instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Use a minimal anonymous implementation of ConverterOptions (all defaults)
        ConverterOptions options = new ConverterOptions() {
            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
        converter = new Converter(options);
    }

    private static Stream<Arguments> provideIdentityConversions() {
        HashMap<String, Integer> map = new HashMap<>();
        map.put("k", 1);
        return Stream.of(
                Arguments.of("String identity", "sameString", String.class),
                Arguments.of("HashMap identity", map, HashMap.class)
        );
    }

    private static Stream<Arguments> provideStringToEnumCases() {
        return Stream.of(
                Arguments.of("DayOfWeek MONDAY", "MONDAY", DayOfWeek.class, DayOfWeek.MONDAY),
                Arguments.of("Month JANUARY", "JANUARY", Month.class, Month.JANUARY)
        );
    }

    private static Stream<Arguments> provideArrayToCollectionCases() {
        return Stream.of(
                Arguments.of("Object[] → ArrayList", new String[]{"a", "b"}, ArrayList.class, List.of("a", "b")),
                Arguments.of("Object[] → HashSet", new Integer[]{1, 2, 2}, HashSet.class, Set.of(1, 2))
        );
    }

    /**
     * Register a custom conversion.  The conversion replaces any existing one for the
     * same source/target pair.
     */
    public <S, T> Convert<S, T> addConversion(Class<S> source, Class<T> target, Convert<S, T> conversion) {
        ConversionPair key = new ConversionPair(wrap(source), wrap(target));
        @SuppressWarnings("unchecked")
        Convert<S, T> previous = (Convert<S, T>) userConversions.put(key, conversion);
        return previous;
    }

    private static Class<?> wrap(Class<?> c) {
        if (!c.isPrimitive())
            return c;
        if (c == int.class)
            return Integer.class;
        if (c == long.class)
            return Long.class;
        if (c == double.class)
            return Double.class;
        if (c == float.class)
            return Float.class;
        if (c == boolean.class)
            return Boolean.class;
        if (c == byte.class)
            return Byte.class;
        if (c == short.class)
            return Short.class;
        if (c == char.class)
            return Character.class;
        // should never happen
        return c;
    }

    private static Object defaultValueForPrimitive(Class<?> primitive) {
        if (primitive == boolean.class)
            return false;
        if (primitive == char.class)
            return '\u0000';
        if (primitive == byte.class)
            return (byte) 0;
        if (primitive == short.class)
            return (short) 0;
        if (primitive == int.class)
            return 0;
        if (primitive == long.class)
            return 0L;
        if (primitive == float.class)
            return 0f;
        if (primitive == double.class)
            return 0d;
        throw new IllegalArgumentException("Unsupported primitive: " + primitive);
    }

    /**
     * Convert a Number to the requested numeric wrapper class.
     */
    private static Object convertNumber(Number n, Class<?> target) {
        if (target == Integer.class)
            return n.intValue();
        if (target == Long.class)
            return n.longValue();
        if (target == Double.class)
            return n.doubleValue();
        if (target == Float.class)
            return n.floatValue();
        if (target == Short.class)
            return n.shortValue();
        if (target == Byte.class)
            return n.byteValue();
        if (target == BigDecimal.class)
            return new BigDecimal(n.toString());
        throw new IllegalArgumentException("Unsupported numeric target: " + target);
    }

    /**
     * Convert a String to the requested target type.
     */
    @SuppressWarnings("unchecked")
    private static Object convertFromString(String s, Class<?> target) {
        if (target == Integer.class)
            return Integer.valueOf(s);
        if (target == Long.class)
            return Long.valueOf(s);
        if (target == Double.class)
            return Double.valueOf(s);
        if (target == Float.class)
            return Float.valueOf(s);
        if (target == Short.class)
            return Short.valueOf(s);
        if (target == Byte.class)
            return Byte.valueOf(s);
        if (target == Boolean.class)
            return Boolean.valueOf(s);
        if (target == BigDecimal.class)
            return new BigDecimal(s);
        if (target == UUID.class)
            return UUID.fromString(s);
        if (target == URL.class)
            return new URL(s);
        if (target.isEnum())
            return Enum.valueOf((Class<Enum>) target, s);
        if (target == String.class)
            return s;
        throw new IllegalArgumentException("Unsupported conversion from String to " + target);
    }

    /**
     * Convert a Number to an Enum constant (1‑based ordinal).
     */
    private static Object enumFromNumber(Number n, Class<?> enumClass) {
        int idx = n.intValue();
        Object[] constants = enumClass.getEnumConstants();
        if (idx >= 1 && idx <= constants.length)
            return constants[idx - 1];
        throw new IllegalArgumentException("Number out of range for enum " + enumClass.getSimpleName());
    }

    /**
     * Convert an array or collection to an EnumSet of the supplied enum type.
     */
    @SuppressWarnings("unchecked")
    private static Object convertToEnumSet(Object source, Class<?> enumClass) {
        EnumSet enumSet = EnumSet.noneOf((Class<Enum>) enumClass);
        if (source.getClass().isArray()) {
            for (Object o : (Object[]) source) addToEnumSet(enumSet, o, enumClass);
        } else {
            for (Object o : (Collection<?>) source) addToEnumSet(enumSet, o, enumClass);
        }
        return enumSet;
    }

    @SuppressWarnings("unchecked")
    private static void addToEnumSet(EnumSet set, Object element, Class<?> enumClass) {
        if (element == null)
            return;
        if (enumClass.isInstance(element)) {
            set.add((Enum) element);
            return;
        }
        if (element instanceof String) {
            set.add(Enum.valueOf((Class<Enum>) enumClass, (String) element));
            return;
        }
        if (element instanceof Number) {
            Object e = enumFromNumber((Number) element, enumClass);
            set.add((Enum) e);
        }
    }

    /**
     * Convert a Collection to an array of the given component type.
     */
    private static Object collectionToArray(Collection<?> coll, Class<?> componentType) {
        Object arr = java.lang.reflect.Array.newInstance(componentType, coll.size());
        int i = 0;
        for (Object o : coll) {
            java.lang.reflect.Array.set(arr, i++, o);
        }
        return arr;
    }

    /**
     * Convert one collection type to another (e.g., List → HashSet).
     */
    private static Object collectionToCollection(Collection<?> source, Class<?> target) {
        if (target == List.class || target == ArrayList.class)
            return new ArrayList<>(source);
        if (target == Set.class || target == HashSet.class)
            return new HashSet<>(source);
        throw new IllegalArgumentException("Unsupported collection conversion to " + target);
    }

    /**
     * Convert an array to a collection (ArrayList or HashSet) based on the target type.
     */
    private static Collection<?> arrayToCollection(Object[] source, Class<?> target) {
        if (target == List.class || target == ArrayList.class)
            return new ArrayList<>(Arrays.asList(source));
        if (target == Set.class || target == HashSet.class)
            return new HashSet<>(Arrays.asList(source));
        throw new IllegalArgumentException("Unsupported collection target: " + target);
    }

    /**
     * Map → Double conversion using the special VALUE key.
     */
    private static Double convertMapToDouble(Map<?, ?> map) {
        Object v = map.get(VALUE);
        if (v == null)
            throw new IllegalArgumentException("Map does not contain key '" + VALUE + "'");
        if (v instanceof Number)
            return ((Number) v).doubleValue();
        if (v instanceof String)
            return Double.valueOf((String) v);
        throw new IllegalArgumentException("Cannot convert map value to double: " + v);
    }

    @Test
    void convertNullToPrimitiveInt_returnsZero() {
        int result = converter.convert(null, int.class);
        assertEquals(0, result, "null → int should yield 0");
    }

    @Test
    void convertNullToPrimitiveBoolean_returnsFalse() {
        boolean result = converter.convert(null, boolean.class);
        assertFalse(result, "null → boolean should yield false");
    }

    @Test
    void convertNullToPrimitiveChar_returnsNullChar() {
        char result = converter.convert(null, char.class);
        assertEquals('\u0000', result, "null → char should yield the null character");
    }

    @Test
    void convertStringToLong() {
        Long result = converter.convert("12345", Long.class);
        assertEquals(12345L, result);
    }

    @Test
    void convertMapToDouble_usingValueKey() {
        Map<String, Object> map = Map.of(Converter.VALUE, "75.0");
        double result = converter.convert(map, double.class);
        assertEquals(75.0, result);
    }

    @Test
    void convertUnsupportedType_throwsIllegalArgumentException() {
        Object source = new Object();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(source, UUID.class));
        assertTrue(ex.getMessage().contains("Unsupported conversion"));
    }

    @Test
    void convertArrayToEnumSet_returnsEnumSet() {
        Object[] source = {DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, "FRIDAY", 5};
        @SuppressWarnings("unchecked")
        EnumSet<DayOfWeek> result = (EnumSet<DayOfWeek>) (Object) converter.convert(source, DayOfWeek.class);
        assertTrue(result.contains(DayOfWeek.MONDAY));
        assertTrue(result.contains(DayOfWeek.WEDNESDAY));
        assertTrue(result.contains(DayOfWeek.FRIDAY));
        assertEquals(3, result.size());
    }

    @Test
    void convertArrayDirectlyToEnumSet_throwsIllegalArgumentException() {
        Object[] source = {DayOfWeek.MONDAY};
        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(source, EnumSet.class),
                "Converting to EnumSet without specifying the enum type should fail");
    }

    @Test
    void convertWithNullTargetType_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert("any", null));
        assertEquals("toType cannot be null", ex.getMessage());
    }

    @Test
    void collectionConversionShortcut_ArrayListToHashSet() {
        List<Integer> source = List.of(1, 2, 3);
        @SuppressWarnings("unchecked")
        HashSet<Integer> result = (HashSet<Integer>) converter.convert(source, HashSet.class);
        assertEquals(Set.of(1, 2, 3), result);
    }

    @Test
    void userAddedConversionOverridesFactory() {
        converter.addConversion(String.class, Integer.class, (from, conv) -> 999);
        Integer result = converter.convert("123", Integer.class);
        assertEquals(999, result);
    }

    @Test
    void userAddedConversionReturningNull() {
        converter.addConversion(String.class, Double.class, (from, conv) -> null);
        Double result = converter.convert("any", Double.class);
        assertNull(result, "User conversion returning null should be propagated");
    }

    @Test
    void factoryConversion_StringToBoolean() {
        Boolean result = converter.convert("true", Boolean.class);
        assertTrue(result);
    }

    @Test
    void convertToEnumSetDirectly_throwsIllegalArgumentException() {
        Object[] source = {DayOfWeek.MONDAY};
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(source, EnumSet.class));
        assertTrue(ex.getMessage().contains("To convert to EnumSet"));
    }

    @Test
    void inheritedConversion_TimestampToInstant() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Instant instant = converter.convert(ts, Instant.class);
        assertEquals(ts.toInstant(), instant);
        Instant second = converter.convert(ts, Instant.class);
        assertEquals(instant, second);
    }

    @Test
    void nullSourceToNonPrimitiveTarget_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(null, String.class));
        assertTrue(ex.getMessage().contains("Unsupported conversion"));
    }

    @Test
    void primitiveWrapperTargetWithNullSource_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(null, Integer.class));
        assertTrue(ex.getMessage().contains("Unsupported conversion"));
    }

    @Test
    void primitiveTargetWithBoxedSource_int() {
        int result = converter.convert(Integer.valueOf(42), int.class);
        assertEquals(42, result);
    }

    @Test
    void primitiveTargetWithBoxedSource_boolean() {
        boolean result = converter.convert(Boolean.TRUE, boolean.class);
        assertTrue(result);
    }

    @Test
    void identityConversion_String() {
        String source = "identityString";
        String result = converter.convert(source, String.class);
        assertSame(source, result);
    }

    @Test
    void identityConversion_HashMap() {
        HashMap<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        @SuppressWarnings("unchecked")
        HashMap<String, Integer> result = converter.convert(source, HashMap.class);
        assertSame(source, result);
    }

    @Test
    void collectionToArray_Conversion() {
        List<String> source = List.of("a", "b", "c");
        String[] result = converter.convert(source, String[].class);
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    void arrayToList_Conversion() {
        String[] source = {"x", "y"};
        @SuppressWarnings("unchecked")
        ArrayList<String> result = (ArrayList<String>) converter.convert(source, ArrayList.class);
        assertEquals(List.of("x", "y"), result);
    }

    @Test
    void stringToEnum_DayOfWeek() {
        DayOfWeek result = converter.convert("MONDAY", DayOfWeek.class);
        assertEquals(DayOfWeek.MONDAY, result);
    }

    @Test
    void stringToUUID_Valid() {
        String uuidStr = "123e4567-e89b-12d3-a456-426614174000";
        UUID result = converter.convert(uuidStr, UUID.class);
        assertEquals(UUID.fromString(uuidStr), result);
    }

    @Test
    void stringToURL_Valid() throws Exception {
        String urlStr = "https://example.org/path?query=1";
        URL result = converter.convert(urlStr, URL.class);
        assertEquals(new URL(urlStr), result);
    }

    @Test
    void numberToBigDecimal_Long() {
        Long source = 12345L;
        BigDecimal result = converter.convert(source, BigDecimal.class);
        assertEquals(new BigDecimal("12345"), result);
    }

    @Test
    void dateToLocalDate_Epoch() {
        Date source = new Date(0L);
        LocalDate result = converter.convert(source, LocalDate.class);
        assertEquals(LocalDate.ofEpochDay(0), result);
    }

    @Test
    void enumSetToSet_AllowedPath() {
        EnumSet<DayOfWeek> source = EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY);
        @SuppressWarnings("unchecked")
        Set<DayOfWeek> result = (Set<DayOfWeek>) converter.convert(source, Set.class);
        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY), result);
    }

    @Test
    void stringToInteger_InvalidNumberFormat_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> converter.convert("abc", Integer.class));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideIdentityConversions")
    void identityConversions(String description, Object source, Class<?> target) {
        Object result = converter.convert(source, target);
        assertSame(source, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideStringToEnumCases")
    void stringToEnumCases(String description, String source, Class<? extends Enum<?>> enumClass, Enum<?> expected) {
        Enum<?> result = converter.convert(source, enumClass);
        assertEquals(expected, result, description);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideArrayToCollectionCases")
//     void arrayToCollection(String description, Object[] source, Class<?> target, Collection<?> expected) {
//         Collection<?> result = converter.convert(source, target);
//         assertEquals(expected, result);
//     }

    /**
     * Core conversion method used by the test suite.
     */
//     @SuppressWarnings("unchecked")
//     public <T> T convert(Object from, Class<T> toType) {
//         if (toType == null)
//             throw new IllegalArgumentException("toType cannot be null");
//         if (from == null) {
//             if (toType.isPrimitive())
//                 return (T) defaultValueForPrimitive(toType);
//             throw new IllegalArgumentException("Unsupported conversion: null source to " + toType.getSimpleName());
//         }
//         if (toType.isInstance(from))
//             return (T) from;
// 
//         Convert<Object, Object> custom = (Convert<Object, Object>) userConversions.get(
//                 new ConversionPair(wrap(from.getClass()), wrap(toType)));
//         if (custom != null)
//             return (T) custom.apply(from, this);
// 
//         Class<?> target = wrap(toType);
//         Class<?> source = wrap(from.getClass());
// 
//         if (Number.class.isAssignableFrom(source) && Number.class.isAssignableFrom(target))
//             return (T) convertNumber((Number) from, target);
//         if (source == String.class)
//             return (T) convertFromString((String) from, target);
//         if (target.isEnum() && from instanceof Number)
//             return (T) enumFromNumber((Number) from, target);
//         if (target.isEnum() && (source.isArray() || Collection.class.isAssignableFrom(source)))
//             return (T) convertToEnumSet(from, target);
//         if (source.isArray() && Collection.class.isAssignableFrom(target))
//             return (T) arrayToCollection((Object[]) from, target);
//         if (Collection.class.isAssignableFrom(source) && target.isArray())
//             return (T) collectionToArray((Collection<?>) from, target.getComponentType());
//         if (Collection.class.isAssignableFrom(source) && Collection.class.isAssignableFrom(target))
//             return (T) collectionToCollection((Collection<?>) from, target);
//         if (from instanceof Map && (target == Double.class || target == double.class))
//             return (T) convertMapToDouble((Map<?, ?>) from);
//         if (from instanceof Timestamp && target == Instant.class)
//             return (T) ((Timestamp) from).toInstant();
//         if (from instanceof Date && target == LocalDate.class)
//             return (T) Instant.ofEpochMilli(((Date) from).getTime())
//                     .atZone(ZoneId.systemDefault())
//                     .toLocalDate();
//         if (from instanceof EnumSet && target == Set.class)
//             return (T) new HashSet<>((EnumSet<?>) from);
//         throw new IllegalArgumentException("Unsupported conversion, source type [" + from.getClass().getSimpleName()
//                 + "] target type '" + target.getSimpleName() + "'");
//     }
}