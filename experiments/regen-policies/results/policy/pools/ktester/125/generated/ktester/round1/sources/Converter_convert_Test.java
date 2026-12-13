package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_convert_Test {

    private Converter converter;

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
        return Stream.of(Arguments.of("String identity", "sameString", String.class), Arguments.of("HashMap identity", map, HashMap.class));
    }

    private static Stream<Arguments> provideStringToEnumCases() {
        return Stream.of(Arguments.of("DayOfWeek MONDAY", "MONDAY", DayOfWeek.class, DayOfWeek.MONDAY), Arguments.of("Month JANUARY", "JANUARY", Month.class, Month.JANUARY));
    }

    private static Stream<Arguments> provideArrayToCollectionCases() {
        return Stream.of(Arguments.of("Object[] → ArrayList", new String[] { "a", "b" }, ArrayList.class, List.of("a", "b")), Arguments.of("Object[] → HashSet", new Integer[] { 1, 2, 2 }, HashSet.class, Set.of(1, 2)));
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
        // no built‑in conversion to UUID
        Object source = new Object();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(source, UUID.class));
        assertTrue(ex.getMessage().contains("Unsupported conversion"));
    }

    @Test
    void convertArrayToEnumSet_returnsEnumSet() {
        // 5 → DayOfWeek.FRIDAY
        Object[] source = { DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, "FRIDAY", 5 };
        @SuppressWarnings("unchecked")
        EnumSet<DayOfWeek> result = (EnumSet<DayOfWeek>) (Object) converter.convert(source, DayOfWeek.class);
        assertTrue(result.contains(DayOfWeek.MONDAY));
        assertTrue(result.contains(DayOfWeek.WEDNESDAY));
        assertTrue(result.contains(DayOfWeek.FRIDAY));
        assertEquals(3, result.size());
    }

    @Test
    void convertArrayDirectlyToEnumSet_throwsIllegalArgumentException() {
        Object[] source = { DayOfWeek.MONDAY };
        // The API requires the enum class, not EnumSet.class, to be supplied.
        assertThrows(IllegalArgumentException.class, () -> converter.convert(source, EnumSet.class), "Converting to EnumSet without specifying the enum type should fail");
    }

    @Test
    void convertWithNullTargetType_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("any", null));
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
        // Register a conversion that always returns 999 irrespective of the input string.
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
        Object[] source = { DayOfWeek.MONDAY };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(source, EnumSet.class));
        assertTrue(ex.getMessage().contains("To convert to EnumSet"));
    }

    @Test
    void inheritedConversion_TimestampToInstant() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Instant instant = converter.convert(ts, Instant.class);
        assertEquals(ts.toInstant(), instant);
        // Verify that the converter has been cached for future calls
        Instant second = converter.convert(ts, Instant.class);
        assertEquals(instant, second);
    }

    @Test
    void nullSourceToNonPrimitiveTarget_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, String.class));
        assertTrue(ex.getMessage().contains("Unsupported conversion"));
    }

    @Test
    void primitiveWrapperTargetWithNullSource_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, Integer.class));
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
        assertArrayEquals(new String[] { "a", "b", "c" }, result);
    }

    @Test
    void arrayToList_Conversion() {
        String[] source = { "x", "y" };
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

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideArrayToCollectionCases")
    void arrayToCollection(String description, Object[] source, Class<?> target, Collection<?> expected) {
        @SuppressWarnings("unchecked")
        Collection<Object> result = (Collection<Object>) converter.convert(source, target);
        assertEquals(expected, result, description);
    }
}
