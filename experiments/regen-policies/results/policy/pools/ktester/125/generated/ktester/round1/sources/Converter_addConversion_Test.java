package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_addConversion_Test {

    private Converter converter;

    /* -----------------------------------------------------------------
     *  Helper for parameterised test data
     *  ----------------------------------------------------------------- */
    private static class TestCase {

        final Class<?> source;

        final Class<?> target;

        final Convert<?> conversion;

        // null, Convert instance, or exception class
        final Object expectedReturn;

        final String description;

        TestCase(Class<?> source, Class<?> target, Convert<?> conversion, Object expectedReturn, String description) {
            this.source = source;
            this.target = target;
            this.conversion = conversion;
            this.expectedReturn = expectedReturn;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance; an anonymous implementation
        // with all default methods is sufficient for the tests.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    /* -----------------------------------------------------------------
     *  17. Parameterised test for simple null‑function and overwrite scenarios
     *  ----------------------------------------------------------------- */
    private static Stream<TestCase> nullFunctionScenarios() {
        Convert<String> real = (Object from, Converter convtr) -> ((Boolean) from) ? "Y" : "N";
        return Stream.of(new TestCase(Boolean.class, String.class, null, null, "First insertion with null conversion function"), new TestCase(Boolean.class, String.class, real, null, "Second insertion replaces null, should return previous null"));
    }

    @Test
    void addConversionRegistersNewConverter_andConvertUsesIt() {
        // GIVEN – a mock Convert that always returns the Integer 42
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = mock(Convert.class);
        when(mockConvert.convert(any(), any(Converter.class))).thenReturn(42);
        // WHEN – we register the conversion and then invoke convert()
        Convert<?> previous = converter.addConversion(String.class, Integer.class, mockConvert);
        Integer result = converter.convert("ignored", Integer.class);
        // THEN – no previous conversion existed, and the result comes from the mock
        assertNull(previous, "First registration should return null (no previous entry)");
        assertEquals(42, result);
        // Verify that the mock was called exactly once with the expected arguments
        verify(mockConvert, times(1)).convert(eq("ignored"), eq(converter));
    }

    @Test
    void addConversionOverridesExistingAndReturnsPrevious() {
        // GIVEN – two different mock converters for the same source/target pair
        @SuppressWarnings("unchecked")
        Convert<Integer> firstMock = mock(Convert.class);
        when(firstMock.convert(any(), any(Converter.class))).thenReturn(1);
        @SuppressWarnings("unchecked")
        Convert<Integer> secondMock = mock(Convert.class);
        when(secondMock.convert(any(), any(Converter.class))).thenReturn(2);
        // Register the first conversion
        Convert<?> previousFirst = converter.addConversion(String.class, Integer.class, firstMock);
        assertNull(previousFirst, "First registration should return null");
        // WHEN – we register a second conversion for the same pair
        Convert<?> previousSecond = converter.addConversion(String.class, Integer.class, secondMock);
        Integer result = converter.convert("any", Integer.class);
        // THEN – the method returns the original converter and the new one is used
        assertSame(firstMock, previousSecond, "Second registration should return the previously stored converter");
        assertEquals(2, result);
        verify(secondMock, times(1)).convert(eq("any"), eq(converter));
        // The first mock must not be called after it has been overridden
        verifyNoMoreInteractions(firstMock);
    }

    @Test
    void addConversionHandlesPrimitiveSourceAndTargetViaWrapperConversion() {
        // GIVEN – a mock Convert for Integer → String conversion
        @SuppressWarnings("unchecked")
        Convert<String> mockConvert = mock(Convert.class);
        when(mockConvert.convert(any(), any(Converter.class))).thenReturn("converted");
        // WHEN – we register using primitive types (int.class, char.class)
        // The method internally converts them to wrapper classes.
        converter.addConversion(int.class, char.class, mockConvert);
        // THEN – converting an int to a Character should delegate to the mock
        // The mock returns the literal string "converted", which is cast to Character.
        // The cast will fail at runtime, but the test only verifies interaction.
        // We therefore only verify the interaction here.
        converter.convert(123, Character.class);
        verify(mockConvert, times(1)).convert(eq(123), eq(converter));
    }

    @Test
    void addConversionReturnsPreviouslyRegisteredConverterWhenOverriding() {
        // GIVEN – two distinct mock converters for Integer → String
        @SuppressWarnings("unchecked")
        Convert<String> first = mock(Convert.class);
        when(first.convert(any(), any(Converter.class))).thenReturn("first");
        @SuppressWarnings("unchecked")
        Convert<String> second = mock(Convert.class);
        when(second.convert(any(), any(Converter.class))).thenReturn("second");
        // Register the first conversion
        converter.addConversion(Integer.class, String.class, first);
        // WHEN – we add a second conversion for the same pair
        Convert<?> returned = converter.addConversion(Integer.class, String.class, second);
        // THEN – the previously stored converter (first) is returned
        assertSame(first, returned);
    }

    /* -----------------------------------------------------------------
     *  1. Add new conversion – normal case
     *  ----------------------------------------------------------------- */
    @Test
    void addNewConversionNormalCase() {
        // lambda conversion: String -> Integer
        Convert<Integer> conv = (Object from, Converter convtr) -> Integer.valueOf((String) from);
        Convert<?> previous = converter.addConversion(String.class, Integer.class, conv);
        assertNull(previous, "When no previous conversion exists the method must return null");
        // verify that the conversion is actually used
        Integer result = converter.convert("123", Integer.class);
        assertEquals(123, result);
    }

    /* -----------------------------------------------------------------
     *  2. Overwrite existing conversion
     *  ----------------------------------------------------------------- */
    @Test
    void overwriteExistingConversionReturnsPrevious() {
        Convert<Integer> first = (Object from, Converter convtr) -> Integer.valueOf((String) from);
        Convert<Integer> second = (Object from, Converter convtr) -> Integer.valueOf((String) from) * 2;
        converter.addConversion(String.class, Integer.class, first);
        Convert<?> returned = converter.addConversion(String.class, Integer.class, second);
        assertSame(first, returned, "The previously stored converter must be returned");
        // ensure the new conversion is used
        Integer result = converter.convert("5", Integer.class);
        assertEquals(10, result);
    }

    /* -----------------------------------------------------------------
     *  3. Primitive source/target handling (two cases)
     *  ----------------------------------------------------------------- */
    @Test
    void primitiveSourceTargetFirstInsertionReturnsNull() {
        Convert<Long> conv = (Object from, Converter convtr) -> ((Number) from).longValue();
        Convert<?> previous = converter.addConversion(int.class, long.class, conv);
        assertNull(previous, "First insertion of primitive pair should return null");
        Long result = converter.convert(42, Long.class);
        assertEquals(42L, result);
    }

    @Test
    void primitiveSourceTargetSecondInsertionReturnsPrevious() {
        Convert<Long> first = (Object from, Converter convtr) -> ((Number) from).longValue();
        Convert<Long> second = (Object from, Converter convtr) -> ((Number) from).longValue() + 1;
        // first insertion (int -> long)
        converter.addConversion(int.class, long.class, first);
        // second insertion (wrapper Integer -> wrapper Long)
        Convert<?> previous = converter.addConversion(Integer.class, Long.class, second);
        assertSame(first, previous, "The previous conversion (created from primitive pair) must be returned");
        Long result = converter.convert(7, Long.class);
        assertEquals(8L, result);
    }

    /* -----------------------------------------------------------------
     *  4. Null source class – expect NPE
     *  ----------------------------------------------------------------- */
    @Test
    void addConversionNullSourceThrowsNPE() {
        Convert<String> conv = (Object from, Converter convtr) -> from.toString();
        assertThrows(NullPointerException.class, () -> converter.addConversion(null, String.class, conv), "Passing null as source class must propagate NullPointerException");
    }

    /* -----------------------------------------------------------------
     *  5. Null target class – expect NPE
     *  ----------------------------------------------------------------- */
    @Test
    void addConversionNullTargetThrowsNPE() {
        Convert<String> conv = (Object from, Converter convtr) -> from.toString();
        assertThrows(NullPointerException.class, () -> converter.addConversion(String.class, null, conv), "Passing null as target class must propagate NullPointerException");
    }

    /* -----------------------------------------------------------------
     *  6. Null conversion function handling
     *  ----------------------------------------------------------------- */
    @Test
    void addConversionNullFunctionAllowed() {
        // first insertion with null conversion function
        Convert<?> previous = converter.addConversion(Boolean.class, String.class, null);
        assertNull(previous, "First insertion with null function should return null");
        // second insertion with a real function – previous should be null (the stored value)
        Convert<String> real = (Object from, Converter convtr) -> ((Boolean) from) ? "Y" : "N";
        Convert<?> previous2 = converter.addConversion(Boolean.class, String.class, real);
        assertNull(previous2, "Replacing a null conversion should return the previously stored null");
    }

    /* -----------------------------------------------------------------
     *  7. Self conversion addition
     *  ----------------------------------------------------------------- */
    @Test
    void selfConversionFirstInsertionReturnsNull() {
        Convert<String> identity = (Object from, Converter convtr) -> (String) from;
        Convert<?> previous = converter.addConversion(String.class, String.class, identity);
        assertNull(previous, "Self‑pair first insertion must return null");
        String result = converter.convert("abc", String.class);
        assertEquals("abc", result);
    }

    @Test
    void selfConversionSecondInsertionReturnsPrevious() {
        Convert<String> first = (Object from, Converter convtr) -> (String) from;
        Convert<String> second = (Object from, Converter convtr) -> ((String) from).toUpperCase();
        converter.addConversion(String.class, String.class, first);
        Convert<?> previous = converter.addConversion(String.class, String.class, second);
        assertSame(first, previous, "Second insertion must return the previously stored Convert");
        String result = converter.convert("xyz", String.class);
        assertEquals("XYZ", result);
    }

    /* -----------------------------------------------------------------
     *  8. Overwrite with same function instance
     *  ----------------------------------------------------------------- */
    @Test
    void overwriteWithSameInstanceReturnsItself() {
        Convert<String> same = (Object from, Converter convtr) -> Double.toString((Double) from);
        // first insertion
        converter.addConversion(Double.class, String.class, same);
        // second insertion with the *same* instance
        Convert<?> previous = converter.addConversion(Double.class, String.class, same);
        assertSame(same, previous, "When the same instance replaces itself, it must be returned");
    }

    /* -----------------------------------------------------------------
     *  9. Different target for same source – distinct keys
     *  ----------------------------------------------------------------- */
    @Test
    void differentTargetForSameSourceAreIndependent() {
        Convert<String> toString = (Object from, Converter convtr) -> Long.toString((Long) from);
        Convert<Integer> toInt = (Object from, Converter convtr) -> ((Long) from).intValue();
        Convert<?> prev1 = converter.addConversion(Long.class, String.class, toString);
        Convert<?> prev2 = converter.addConversion(Long.class, Integer.class, toInt);
        assertNull(prev1, "First insertion for Long→String must return null");
        assertNull(prev2, "First insertion for Long→Integer must also return null");
        assertEquals("99", converter.convert(99L, String.class));
        assertEquals(99, converter.convert(99L, Integer.class));
    }

    /* -----------------------------------------------------------------
     * 10. Primitive source, wrapper target handling (two cases)
     * ----------------------------------------------------------------- */
    @Test
    void primitiveSourceWrapperTargetFirstReturnsNull() {
        Convert<Integer> conv = (Object from, Converter convtr) -> ((Number) from).intValue();
        Convert<?> previous = converter.addConversion(short.class, Integer.class, conv);
        assertNull(previous, "First insertion (short → Integer) must return null");
        Integer result = converter.convert((short) 7, Integer.class);
        assertEquals(7, result);
    }

    @Test
    void primitiveSourceWrapperTargetSecondReturnsPrevious() {
        Convert<Integer> first = (Object from, Converter convtr) -> ((Number) from).intValue();
        Convert<Integer> second = (Object from, Converter convtr) -> ((Number) from).intValue() + 10;
        // first insertion using primitive source
        converter.addConversion(short.class, Integer.class, first);
        // second insertion using wrapper source + primitive target
        Convert<?> previous = converter.addConversion(Short.class, int.class, second);
        assertSame(first, previous, "The previous conversion (created from primitive pair) must be returned");
        Integer result = converter.convert((short) 3, Integer.class);
        assertEquals(13, result);
    }

    /* -----------------------------------------------------------------
     * 11. Array class handling
     * ----------------------------------------------------------------- */
    @Test
    void arrayToListFirstInsertionReturnsNull() {
        Convert<List<?>> conv = (Object from, Converter convtr) -> Arrays.asList((String[]) from);
        Convert<?> previous = converter.addConversion(String[].class, List.class, conv);
        assertNull(previous, "First array→list conversion must return null");
        List<?> list = converter.convert(new String[] { "a", "b" }, List.class);
        assertEquals(Arrays.asList("a", "b"), list);
    }

    @Test
    void arrayToListSecondInsertionReturnsPrevious() {
        Convert<List<?>> first = (Object from, Converter convtr) -> Arrays.asList((String[]) from);
        Convert<List<?>> second = (Object from, Converter convtr) -> Collections.emptyList();
        converter.addConversion(String[].class, List.class, first);
        Convert<?> previous = converter.addConversion(String[].class, List.class, second);
        assertSame(first, previous, "Overwriting the array→list conversion must return the prior Convert");
        List<?> list = converter.convert(new String[] { "x" }, List.class);
        assertTrue(list.isEmpty(), "Second conversion returns empty list");
    }

    /* -----------------------------------------------------------------
     * 12. Interface to implementation conversion
     * ----------------------------------------------------------------- */
    @Test
    void interfaceToSuperInterfaceFirstReturnsNull() {
        Convert<Collection<?>> conv = (Object from, Converter convtr) -> (Collection<?>) from;
        Convert<?> previous = converter.addConversion(List.class, Collection.class, conv);
        assertNull(previous, "First List→Collection conversion must return null");
        List<Integer> src = List.of(1, 2);
        Collection<?> result = converter.convert(src, Collection.class);
        assertSame(src, result);
    }

    @Test
    void reverseInterfaceConversionFirstReturnsNull() {
        Convert<List<?>> conv = (Object from, Converter convtr) -> new ArrayList<>((Collection<?>) from);
        Convert<?> previous = converter.addConversion(Collection.class, List.class, conv);
        assertNull(previous, "First Collection→List conversion must return null");
        Set<String> src = Set.of("a", "b");
        List<?> result = converter.convert(src, List.class);
        assertEquals(Arrays.asList("a", "b"), result);
    }

    /* -----------------------------------------------------------------
     * 13. Null conversion function after non‑null
     * ----------------------------------------------------------------- */
    @Test
    void replaceNonNullWithNullReturnsPrevious() {
        Convert<String> nonNull = (Object from, Converter convtr) -> ((Character) from).toString();
        // first insertion – non‑null
        converter.addConversion(Character.class, String.class, nonNull);
        // second insertion – null
        Convert<?> previous = converter.addConversion(Character.class, String.class, null);
        assertSame(nonNull, previous, "Replacing a real conversion with null must return the previous Convert");
    }

    /* -----------------------------------------------------------------
     * 14. Same source‑target order but primitive vs wrapper
     * ----------------------------------------------------------------- */
    @Test
    void primitiveWrapperNormalizationFirstReturnsNull() {
        Convert<Boolean> conv = (Object from, Converter convtr) -> ((Boolean) from) ? Boolean.TRUE : Boolean.FALSE;
        Convert<?> previous = converter.addConversion(boolean.class, Boolean.class, conv);
        assertNull(previous, "First primitive→wrapper insertion must return null");
        Boolean result = converter.convert(true, Boolean.class);
        assertTrue(result);
    }

    @Test
    void wrapperPrimitiveNormalizationSecondReturnsPrevious() {
        Convert<Boolean> first = (Object from, Converter convtr) -> ((Boolean) from) ? Boolean.TRUE : Boolean.FALSE;
        Convert<Boolean> second = (Object from, Converter convtr) -> ((Boolean) from);
        // first insertion (primitive → wrapper)
        converter.addConversion(boolean.class, Boolean.class, first);
        // second insertion (wrapper → primitive)
        Convert<?> previous = converter.addConversion(Boolean.class, boolean.class, second);
        assertSame(first, previous, "Normalization must cause the second insertion to return the first Convert");
        Boolean result = converter.convert(false, Boolean.class);
        assertFalse(result);
    }

    /* -----------------------------------------------------------------
     * 15. Invalid class type handling (void) – expect IllegalArgumentException
     * ----------------------------------------------------------------- */
    @Test
    void addConversionVoidSourceThrowsIllegalArgumentException() {
        Convert<String> conv = (Object from, Converter convtr) -> from.toString();
        assertThrows(IllegalArgumentException.class, () -> converter.addConversion(void.class, String.class, conv), "Using void.class as source must propagate IllegalArgumentException");
    }

    @Test
    void addConversionVoidTargetThrowsIllegalArgumentException() {
        Convert<String> conv = (Object from, Converter convtr) -> from.toString();
        assertThrows(IllegalArgumentException.class, () -> converter.addConversion(String.class, void.class, conv), "Using void.class as target must propagate IllegalArgumentException");
    }

    /* -----------------------------------------------------------------
     *  16. Primitive source/target handling test using mocks (covers mock verification)
     *  ----------------------------------------------------------------- */
    @Test
    void addConversionHandlesPrimitiveSourceAndTargetViaWrapperConversion_MockVerification() {
        @SuppressWarnings("unchecked")
        Convert<Character> mockConvert = mock(Convert.class);
        when(mockConvert.convert(any(), any(Converter.class))).thenReturn('c');
        // register using primitive types
        converter.addConversion(int.class, char.class, mockConvert);
        // invoke conversion – we only verify interaction, not the cast result
        converter.convert(123, Character.class);
        verify(mockConvert, times(1)).convert(eq(123), eq(converter));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullFunctionScenarios")
    void parameterisedNullFunctionScenarios(TestCase tc) {
        Convert<?> previous = converter.addConversion(tc.source, tc.target, tc.conversion);
        if (tc.expectedReturn == null) {
            assertNull(previous, tc.description);
        } else {
            assertSame(tc.expectedReturn, previous, tc.description);
        }
    }
}
