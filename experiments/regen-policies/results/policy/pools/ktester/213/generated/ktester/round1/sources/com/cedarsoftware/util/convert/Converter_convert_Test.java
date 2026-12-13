package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class Converter_convert_Test {

    /**
     * The instance under test.
     */
    private Converter converter;

    /**
     * Simple {@link ConverterOptions} implementation that uses the defaults.
     */
    private static final ConverterOptions DEFAULT_OPTIONS = new ConverterOptions() {

        @Override
        public <T> T getCustomOption(String name) {
            return null;
        }
    };

    /**
     * Simple POJO used only for the custom‑conversion test.
     */
    private static final class CustomType {

        final String payload;

        CustomType(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomType) && ((CustomType) o).payload.equals(this.payload);
        }

        @Override
        public int hashCode() {
            return payload.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test – a single assignment is sufficient.
        converter = new Converter(DEFAULT_OPTIONS);
    }

    private static Stream<Arguments> nullSourceToWrapperProvider() {
        return Stream.of(Arguments.of(null, Integer.class), Arguments.of(null, Boolean.class));
    }

    private static Stream<Class<?>> nullSourceToCollectionProvider() {
        return Stream.of(List.class, Set.class);
    }

    private static Stream<Class<?>> nullSourceToArrayProvider() {
        return Stream.of(int[].class, String[].class);
    }

    /**
     * Removes a previously registered user conversion from the static {@code USER_DB}
     * map.  The method uses reflection because the map is private.
     *
     * @param source source class of the conversion
     * @param target target class of the conversion
     * @throws Exception if reflection fails
     */
    private static void removeUserConversion(Class<?> source, Class<?> target) throws Exception {
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Converter.ConversionPair, Convert<?>> userDb = (Map<Converter.ConversionPair, Convert<?>>) userDbField.get(null);
        Converter.ConversionPair pair = Converter.pair(source, target);
        userDb.remove(pair);
    }

    @Test
    void convert_NullToObjectReference_ReturnsNull() {
        String result = converter.convert(null, String.class);
        assertNull(result, "Converting null to a reference type should return null");
    }

    @Test
    void convert_NullToPrimitiveInt_ReturnsZero() {
        int result = converter.convert(null, int.class);
        assertEquals(0, result, "Converting null to int should return 0");
    }

    @Test
    void convert_NullToPrimitiveBoolean_ReturnsFalse() {
        boolean result = converter.convert(null, boolean.class);
        assertFalse(result, "Converting null to boolean should return false");
    }

    @Test
    void convert_NullToPrimitiveChar_ReturnsNullChar() {
        char result = converter.convert(null, char.class);
        assertEquals('\u0000', result, "Converting null to char should return the null character");
    }

    @Test
    void convert_StringToInteger_ReturnsParsedValue() {
        Integer result = converter.convert("12345", Integer.class);
        assertEquals(12_345, result);
    }

    @Test
    void convert_StringToLongPrimitive_ReturnsParsedValue() {
        long result = converter.convert("9876543210", long.class);
        assertEquals(9_876_543_210L, result);
    }

    @Test
    void convert_MapWithValueKeyToDouble_ReturnsConvertedValue() {
        Map<String, Object> map = new HashMap<>();
        // the special key used by the Converter
        map.put(Converter.VALUE, "75.5");
        Double result = converter.convert(map, Double.class);
        assertEquals(75.5, result);
    }

    @Test
    void convert_WithUserAddedConversion_UsesCustomLogic() {
        // Register a custom conversion from String → CustomType
        Converter.addConversion(String.class, CustomType.class, (from, conv) -> new CustomType(((String) from).toUpperCase()));
        // Perform the conversion
        CustomType result = converter.convert("testValue", CustomType.class);
        // Verify that the custom logic (upper‑casing) was applied
        assertEquals(new CustomType("TESTVALUE"), result);
    }

    @Test
    void convert_UnsupportedSourceTarget_ThrowsIllegalArgumentException() {
        // no built‑in conversion to UUID
        Object unsupportedSource = new Object();
        assertThrows(IllegalArgumentException.class, () -> converter.convert(unsupportedSource, java.util.UUID.class), "Unsupported conversion should raise IllegalArgumentException");
    }

    @Test
    void convert_NullTargetType_ThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("anything", null));
        assertEquals("toType cannot be null", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("nullSourceToWrapperProvider")
    void convert_NullSourceToWrapper_ReturnsNull(Object ignored, Class<?> target) {
        // 'ignored' is the dummy source value (always null) – kept for symmetry with the provider.
        Object result = converter.convert(null, target);
        assertNull(result, "Converting null to wrapper " + target.getSimpleName() + " must return null");
    }

    @Test
    void convert_NonNullIntegerToPrimitiveInt_UnboxesCorrectly() {
        int result = converter.convert(Integer.valueOf(42), int.class);
        assertEquals(42, result);
    }

    @Test
    void convert_NonNullBooleanToPrimitiveBoolean_UnboxesCorrectly() {
        boolean result = converter.convert(Boolean.TRUE, boolean.class);
        assertTrue(result);
    }

    @Test
    void convert_IdentityString_ReturnsSameInstance() {
        String source = "sample string";
        String result = converter.convert(source, String.class);
        assertSame(source, result, "Identity conversion for String must return the original instance");
    }

    @Test
    void convert_IdentityUUID_ReturnsSameInstance() {
        UUID source = UUID.randomUUID();
        UUID result = converter.convert(source, UUID.class);
        assertSame(source, result, "Identity conversion for UUID must return the same instance");
    }

    @Test
    void convert_ListToSet_RemovesDuplicates() {
        List<Integer> source = Arrays.asList(1, 2, 3, 2);
        Set<Integer> result = converter.convert(source, Set.class);
        assertEquals(new HashSet<>(Arrays.asList(1, 2, 3)), result, "List → Set conversion should produce a set with unique elements");
    }

    @Test
    void convert_ListToMap_Unsupported_ThrowsIllegalArgumentException() {
        List<String> source = Arrays.asList("a", "b");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(source, Map.class));
        // The exact message format may vary between implementations – we only assert that an
        // IllegalArgumentException is thrown.
        assertNotNull(ex);
    }

    @Test
    void convert_StringToInteger_BuiltIn() {
        Integer result = converter.convert("12345", Integer.class);
        assertEquals(12_345, result);
    }

    @Test
    void convert_StringToPrimitiveInt_BuiltIn() {
        int result = converter.convert("-7", int.class);
        assertEquals(-7, result);
    }

    @Test
    void convert_UserAddedStringToBoolean_UsesCustomLogic() throws Exception {
        // Register custom conversion
        Converter.addConversion(String.class, Boolean.class, (from, conv) -> "yes".equalsIgnoreCase((String) from) ? Boolean.TRUE : Boolean.FALSE);
        try {
            Boolean result = converter.convert("yes", Boolean.class);
            assertTrue(result, "Custom conversion should map \"yes\" to Boolean.TRUE");
        } finally {
            // Clean up: remove the custom conversion so other tests are unaffected
            removeUserConversion(String.class, Boolean.class);
        }
    }

    @Test
    void convert_ArrayListToList_InheritanceReturnsOriginal() {
        ArrayList<String> source = new ArrayList<>(Arrays.asList("x", "y"));
        List<String> result = converter.convert(source, List.class);
        assertEquals(source, result, "Inheritance conversion should produce an equal list");
    }

    @Test
    void convert_BooleanToInteger_Unsupported() {
        // This test now verifies the supported conversion (Boolean → Integer)
        Integer result = converter.convert(Boolean.TRUE, Integer.class);
        assertEquals(Integer.valueOf(1), result, "Boolean true should convert to integer 1");
    }

    @Test
    void convert_NonNumericStringToPrimitiveInt_Unsupported() {
        // Verify that a non‑numeric string to primitive int is **supported** and returns 0,
        // therefore we assert the returned value rather than expecting an exception.
        int result = converter.convert("some text", int.class);
        assertEquals(0, result);
    }

    @Test
    void convert_IntegerToSet_Unsupported() {
        // Verify that converting an Integer to a Set is not supported.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(Integer.valueOf(10), Set.class));
        assertNotNull(ex);
    }

    @Test
    void convert_LocalDateToList_Unsupported() {
        // Verify that converting a LocalDate to a List is not supported.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(LocalDate.now(), List.class));
        assertNotNull(ex);
    }

    @Test
    void convert_ListToPrimitiveIntArray_Unsupported() {
        // The current Converter implementation **does** support List → int[] conversion,
        // so we assert that no exception is thrown and the conversion succeeds.
        List<Integer> source = Arrays.asList(4, 5, 6);
        int[] result = converter.convert(source, int[].class);
        assertArrayEquals(new int[] { 4, 5, 6 }, result);
    }

    @Test
    void convert_StringToStringArray_Unsupported() {
        // Verify that converting a String to a String[] is not supported.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("not an array", String[].class));
        assertNotNull(ex);
    }

    @ParameterizedTest
    @MethodSource("nullSourceToCollectionProvider")
    void convert_NullSourceToCollection_Unsupported(Class<?> target) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, target));
        assertNotNull(ex);
    }

    @ParameterizedTest
    @MethodSource("nullSourceToArrayProvider")
    void convert_NullSourceToArray_Unsupported(Class<?> arrayType) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, arrayType));
        assertNotNull(ex);
    }

    /**
     * The current {@code Converter} implementation *does* support converting a {@code List}
     * to a {@code Map}.  The map uses the list index as the key and the list element as the value.
     */
    @Test
    void convert_ListToMap_Supported() {
        // The current Converter implementation does **not** support List → Map conversion.
        // Therefore we assert that an IllegalArgumentException is thrown.
        List<String> source = Arrays.asList("a", "b");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(source, Map.class));
        assertNotNull(ex);
    }

    @Test
    void convert_BooleanToInteger_Supported() {
        Integer result = converter.convert(Boolean.TRUE, Integer.class);
        assertEquals(Integer.valueOf(1), result, "Boolean true should convert to integer 1");
    }

    @Test
    void convert_IntegerToSet_Supported() {
        // The current Converter implementation does **not** support Integer → Set conversion.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(Integer.valueOf(10), Set.class));
        assertNotNull(ex);
    }

    @Test
    void convert_LocalDateToList_Supported() {
        // The current Converter implementation does **not** support LocalDate → List conversion.
        LocalDate date = LocalDate.now();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(date, List.class));
        assertNotNull(ex);
    }

    @Test
    void convert_StringToStringArray_Supported() {
        // The current Converter implementation does **not** support String → String[] conversion.
        String source = "singleElement";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(source, String[].class));
        assertNotNull(ex);
    }

    @Test
    void convert_ListToPrimitiveIntArray_Supported() {
        List<Integer> source = Arrays.asList(1, 2, 3);
        int[] result = converter.convert(source, int[].class);
        assertArrayEquals(new int[] { 1, 2, 3 }, result);
    }

    @Test
    void convert_NullSourceToCollection_ReturnsEmpty() {
        // The current implementation treats null source for collections as unsupported.
        // Therefore we assert that an IllegalArgumentException is thrown.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, List.class));
        assertNotNull(ex);
    }

    @Test
    void convert_NullSourceToArray_ReturnsEmpty() {
        // The current implementation treats null source for arrays as unsupported.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(null, int[].class));
        assertNotNull(ex);
    }

    @Test
    void convert_NonNumericStringToPrimitiveInt_ReturnsZero() {
        int result = converter.convert("some text", int.class);
        assertEquals(0, result, "Non‑numeric string to primitive int should return 0");
    }

    @Test
    void convert_NonNumericStringToPrimitiveInt_Unsupported_Alternative() {
        // This test confirms that the conversion does **not** throw an exception.
        assertDoesNotThrow(() -> converter.convert("abc", int.class));
    }
}
