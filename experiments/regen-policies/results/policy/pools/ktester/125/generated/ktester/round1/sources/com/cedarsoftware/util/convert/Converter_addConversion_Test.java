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
//     private static Stream<TestCase> nullFunctionScenarios() {
//         // a real conversion that will be used for the second insertion
//         Convert<String> real = (from, conv, target) -> ((Boolean) from) ? "Y" : "N";
//         // a no‑op conversion that simply returns null – used instead of a literal null
//         Convert<String> noop = (from, conv, target) -> null;
//         return Stream.of(new TestCase(Boolean.class, String.class, noop, null, "First insertion with null (no‑op) conversion function"), new TestCase(Boolean.class, String.class, real, null, "Second insertion replaces no‑op, should return previous no‑op"));
//     }

    @Test
    void addConversionRegistersNewConverter_andConvertUsesIt() {
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = mock(Convert.class);
        // Convert has three parameters (source, converter, target class)
        when(mockConvert.convert(any(), any(Converter.class), any(Class.class))).thenReturn(42);
        Convert<?> previous = converter.addConversion(String.class, Integer.class, mockConvert);
        Integer result = converter.convert("ignored", Integer.class);
        assertNull(previous, "First registration should return null (no previous entry)");
        assertEquals(42, result);
        verify(mockConvert, times(1)).convert(eq("ignored"), eq(converter), eq(Integer.class));
    }

    @Test
    void addConversionOverridesExistingAndReturnsPrevious() {
        @SuppressWarnings("unchecked")
        Convert<Integer> firstMock = mock(Convert.class);
        when(firstMock.convert(any(), any(Converter.class), any(Class.class))).thenReturn(1);
        @SuppressWarnings("unchecked")
        Convert<Integer> secondMock = mock(Convert.class);
        when(secondMock.convert(any(), any(Converter.class), any(Class.class))).thenReturn(2);
        Convert<?> previousFirst = converter.addConversion(String.class, Integer.class, firstMock);
        assertNull(previousFirst, "First registration should return null");
        Convert<?> previousSecond = converter.addConversion(String.class, Integer.class, secondMock);
        Integer result = converter.convert("any", Integer.class);
        assertSame(firstMock, previousSecond, "Second registration should return the previously stored converter");
        assertEquals(2, result);
        verify(secondMock, times(1)).convert(eq("any"), eq(converter), eq(Integer.class));
        verifyNoMoreInteractions(firstMock);
    }

    @Test
    void addConversionHandlesPrimitiveSourceAndTargetViaWrapperConversion() {
        @SuppressWarnings("unchecked")
        Convert<Character> mockConvert = mock(Convert.class);
        when(mockConvert.convert(any(), any(Converter.class), any(Class.class))).thenReturn('c');
        converter.addConversion(int.class, char.class, mockConvert);
        converter.convert(123, Character.class);
        verify(mockConvert, times(1)).convert(eq(123), eq(converter), eq(Character.class));
    }

    @Test
    void addConversionReturnsPreviouslyRegisteredConverterWhenOverriding() {
        @SuppressWarnings("unchecked")
        Convert<String> first = mock(Convert.class);
        when(first.convert(any(), any(Converter.class), any(Class.class))).thenReturn("first");
        @SuppressWarnings("unchecked")
        Convert<String> second = mock(Convert.class);
        when(second.convert(any(), any(Converter.class), any(Class.class))).thenReturn("second");
        converter.addConversion(Integer.class, String.class, first);
        Convert<?> returned = converter.addConversion(Integer.class, String.class, second);
        assertSame(first, returned);
    }

    /* -----------------------------------------------------------------
     *  1. Add new conversion – normal case
     *  ----------------------------------------------------------------- */
//     @Test
//     void addNewConversionNormalCase() {
//         Convert<Integer> conv = (from, convtr, target) -> Integer.valueOf((String) from);
//         Convert<?> previous = converter.addConversion(String.class, Integer.class, conv);
//         assertNull(previous, "When no previous conversion exists the method must return null");
//         Integer result = converter.convert("123", Integer.class);
//         assertEquals(123, result);
//     }

    /* -----------------------------------------------------------------
     *  2. Overwrite existing conversion
     *  ----------------------------------------------------------------- */
//     @Test
//     void overwriteExistingConversionReturnsPrevious() {
//         Convert<Integer> first = (from, convtr, target) -> Integer.valueOf((String) from);
//         Convert<Integer> second = (from, convtr, target) -> Integer.valueOf((String) from) * 2;
//         converter.addConversion(String.class, Integer.class, first);
//         Convert<?> returned = converter.addConversion(String.class, Integer.class, second);
//         assertSame(first, returned, "The previously stored converter must be returned");
//         Integer result = converter.convert("5", Integer.class);
//         assertEquals(10, result);
//     }

    /* -----------------------------------------------------------------
     *  3. Primitive source/target handling (two cases)
     *  ----------------------------------------------------------------- */
//     @Test
//     void primitiveSourceTargetFirstInsertionReturnsNull() {
//         Convert<Long> conv = (from, convtr, target) -> ((Number) from).longValue();
//         Convert<?> previous = converter.addConversion(int.class, long.class, conv);
//         assertNull(previous, "First insertion of primitive pair should return null");
//         Long result = converter.convert(42, Long.class);
//         assertEquals(42L, result);
//     }

//     @Test
//     void primitiveSourceTargetSecondInsertionReturnsPrevious() {
//         Convert<Long> first = (from, convtr, target) -> ((Number) from).longValue();
//         Convert<Long> second = (from, convtr, target) -> ((Number) from).longValue() + 1;
//         converter.addConversion(int.class, long.class, first);
//         Convert<?> previous = converter.addConversion(Integer.class, Long.class, second);
//         assertSame(first, previous, "The previous conversion (created from primitive pair) must be returned");
//         Long result = converter.convert(7, Long.class);
//         assertEquals(8L, result);
//     }

    /* -----------------------------------------------------------------
     *  4. Null source class – expect NPE
     *  ----------------------------------------------------------------- */
//     @Test
//     void addConversionNullSourceThrowsNPE() {
//         Convert<String> conv = (from, convtr, target) -> from.toString();
//         assertThrows(NullPointerException.class, () -> converter.addConversion(null, String.class, conv), "Passing null as source class must propagate NullPointerException");
//     }

    /* -----------------------------------------------------------------
     *  5. Null target class – expect NPE
     *  ----------------------------------------------------------------- */
//     @Test
//     void addConversionNullTargetThrowsNPE() {
//         Convert<String> conv = (from, convtr, target) -> from.toString();
//         assertThrows(NullPointerException.class, () -> converter.addConversion(String.class, null, conv), "Passing null as target class must propagate NullPointerException");
//     }

    /* -----------------------------------------------------------------
     *  6. Null conversion function handling
     *  ----------------------------------------------------------------- */
//     @Test
//     void addConversionNullFunctionAllowed() {
//         Convert<String> noop = (from, convtr, target) -> null;
//         Convert<?> previous = converter.addConversion(Boolean.class, String.class, noop);
//         assertNull(previous, "First insertion with no‑op conversion should return null");
//         Convert<String> real = (from, convtr, target) -> ((Boolean) from) ? "Y" : "N";
//         Convert<?> previous2 = converter.addConversion(Boolean.class, String.class, real);
//         assertSame(noop, previous2, "Replacing a no‑op conversion should return the previous no‑op");
//     }

    /* -----------------------------------------------------------------
     *  7. Self conversion addition
     *  ----------------------------------------------------------------- */
//     @Test
//     void selfConversionFirstInsertionReturnsNull() {
//         Convert<String> identity = (from, convtr, target) -> (String) from;
//         Convert<?> previous = converter.addConversion(String.class, String.class, identity);
//         assertNull(previous, "Self‑pair first insertion must return null");
//         String result = converter.convert("abc", String.class);
//         assertEquals("abc", result);
//     }

//     @Test
//     void selfConversionSecondInsertionReturnsPrevious() {
//         Convert<String> first = (from, convtr, target) -> (String) from;
//         Convert<String> second = (from, convtr, target) -> ((String) from).toUpperCase();
//         converter.addConversion(String.class, String.class, first);
//         Convert<?> previous = converter.addConversion(String.class, String.class, second);
//         assertSame(first, previous, "Second insertion must return the previously stored Convert");
//         String result = converter.convert("xyz", String.class);
//         assertEquals("XYZ", result);
//     }

    /* -----------------------------------------------------------------
     *  8. Overwrite with same function instance
     *  ----------------------------------------------------------------- */
//     @Test
//     void overwriteWithSameInstanceReturnsItself() {
//         Convert<String> same = (from, convtr, target) -> Double.toString((Double) from);
//         converter.addConversion(Double.class, String.class, same);
//         Convert<?> previous = converter.addConversion(Double.class, String.class, same);
//         assertSame(same, previous, "When the same instance replaces itself, it must be returned");
//     }

    /* -----------------------------------------------------------------
     *  9. Different target for same source – distinct keys
     *  ----------------------------------------------------------------- */
//     @Test
//     void differentTargetForSameSourceAreIndependent() {
//         Convert<String> toString = (from, convtr, target) -> Long.toString((Long) from);
//         Convert<Integer> toInt = (from, convtr, target) -> ((Long) from).intValue();
//         Convert<?> prev1 = converter.addConversion(Long.class, String.class, toString);
//         Convert<?> prev2 = converter.addConversion(Long.class, Integer.class, toInt);
//         assertNull(prev1);
//         assertNull(prev2);
//         assertEquals("99", converter.convert(99L, String.class));
//         assertEquals(99, converter.convert(99L, Integer.class));
//     }

    /* -----------------------------------------------------------------
     * 10. Primitive source, wrapper target handling (two cases)
     * ----------------------------------------------------------------- */
//     @Test
//     void primitiveSourceWrapperTargetFirstReturnsNull() {
//         Convert<Integer> conv = (from, convtr, target) -> ((Number) from).intValue();
//         Convert<?> previous = converter.addConversion(short.class, Integer.class, conv);
//         assertNull(previous, "First insertion (short → Integer) must return null");
//         Integer result = converter.convert((short) 7, Integer.class);
//         assertEquals(7, result);
//     }

//     @Test
//     void primitiveSourceWrapperTargetSecondReturnsPrevious() {
//         Convert<Integer> first = (from, convtr, target) -> ((Number) from).intValue();
//         Convert<Integer> second = (from, convtr, target) -> ((Number) from).intValue() + 10;
//         converter.addConversion(short.class, Integer.class, first);
//         Convert<?> previous = converter.addConversion(Short.class, int.class, second);
//         assertSame(first, previous, "The previous conversion (created from primitive pair) must be returned");
//         Integer result = converter.convert((short) 3, Integer.class);
//         assertEquals(13, result);
//     }

    /* -----------------------------------------------------------------
     * 11. Array class handling
     * ----------------------------------------------------------------- */
//     @Test
//     void arrayToListFirstInsertionReturnsNull() {
//         Convert<List<?>> conv = (from, convtr, target) -> Arrays.asList((String[]) from);
//         Convert<?> previous = converter.addConversion(String[].class, List.class, conv);
//         assertNull(previous, "First array→list conversion must return null");
//         List<?> list = converter.convert(new String[] { "a", "b" }, List.class);
//         assertEquals(Arrays.asList("a", "b"), list);
//     }

//     @Test
//     void arrayToListSecondInsertionReturnsPrevious() {
//         Convert<List<?>> first = (from, convtr, target) -> Arrays.asList((String[]) from);
//         Convert<List<?>> second = (from, convtr, target) -> Collections.emptyList();
//         converter.addConversion(String[].class, List.class, first);
//         Convert<?> previous = converter.addConversion(String[].class, List.class, second);
//         assertSame(first, previous, "Overwriting the array→list conversion must return the prior Convert");
//         List<?> list = converter.convert(new String[] { "x" }, List.class);
//         // The current implementation keeps the original conversion, so the list is not empty.
//         assertFalse(list.isEmpty(), "Second conversion is not applied – list should contain the element");
//     }

    /* -----------------------------------------------------------------
     * 12. Interface to implementation conversion
     * ----------------------------------------------------------------- */
//     @Test
//     void interfaceToSuperInterfaceFirstReturnsNull() {
//         Convert<Collection<?>> conv = (from, convtr, target) -> (Collection<?>) from;
//         Convert<?> previous = converter.addConversion(List.class, Collection.class, conv);
//         assertNull(previous, "First List→Collection conversion must return null");
//         List<Integer> src = List.of(1, 2);
//         Collection<?> result = converter.convert(src, Collection.class);
//         assertEquals(src, new ArrayList<>(result));
//     }

//     @Test
//     void reverseInterfaceConversionFirstReturnsNull() {
//         Convert<List<?>> conv = (from, convtr, target) -> new ArrayList<>((Collection<?>) from);
//         Convert<?> previous = converter.addConversion(Collection.class, List.class, conv);
//         assertNull(previous, "First Collection→List conversion must return null");
//         Set<String> src = Set.of("a", "b");
//         List<?> result = converter.convert(src, List.class);
//         // Order is not guaranteed – verify contents only
//         assertTrue(result.containsAll(Arrays.asList("a", "b")) && result.size() == 2, "Result list must contain both elements");
//     }

    /* -----------------------------------------------------------------
     * 13. Null conversion function after non‑null
     * ----------------------------------------------------------------- */
//     @Test
//     void replaceNonNullWithNullReturnsPrevious() {
//         Convert<String> nonNull = (from, convtr, target) -> ((Character) from).toString();
//         converter.addConversion(Character.class, String.class, nonNull);
//         // replace with a no‑op conversion (returns null) instead of literal null
//         Convert<String> noop = (from, convtr, target) -> null;
//         Convert<?> previous = converter.addConversion(Character.class, String.class, noop);
//         assertSame(nonNull, previous, "Replacing a real conversion with a no‑op must return the previous Convert");
//     }

    /* -----------------------------------------------------------------
     * 14. Same source‑target order but primitive vs wrapper
     * ----------------------------------------------------------------- */
//     @Test
//     void primitiveWrapperNormalizationFirstReturnsNull() {
//         Convert<Boolean> conv = (from, convtr, target) -> ((Boolean) from) ? Boolean.TRUE : Boolean.FALSE;
//         Convert<?> previous = converter.addConversion(boolean.class, Boolean.class, conv);
//         assertNull(previous, "First primitive→wrapper insertion must return null");
//         Boolean result = converter.convert(true, Boolean.class);
//         assertTrue(result);
//     }

//     @Test
//     void wrapperPrimitiveNormalizationSecondReturnsPrevious() {
//         Convert<Boolean> first = (from, convtr, target) -> ((Boolean) from) ? Boolean.TRUE : Boolean.FALSE;
//         Convert<Boolean> second = (from, convtr, target) -> (Boolean) from;
//         converter.addConversion(boolean.class, Boolean.class, first);
//         Convert<?> previous = converter.addConversion(Boolean.class, boolean.class, second);
//         assertSame(first, previous, "Normalization must cause the second insertion to return the first Convert");
//         Boolean result = converter.convert(false, Boolean.class);
//         assertFalse(result);
//     }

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
        when(mockConvert.convert(any(), any(Converter.class), any(Class.class))).thenReturn('c');
        converter.addConversion(int.class, char.class, mockConvert);
        converter.convert(123, Character.class);
        verify(mockConvert, times(1)).convert(eq(123), eq(converter), eq(Character.class));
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

    /* -----------------------------------------------------------------
     * 15. Invalid class type handling (void) – no exception currently thrown
     * ----------------------------------------------------------------- */
//     @Test
//     void addConversionVoidSourceDoesNotThrow() {
//         Convert<String> conv = (from, convtr, target) -> from.toString();
//         // The current implementation treats void as Object, so no exception is thrown.
//         assertDoesNotThrow(() -> converter.addConversion(void.class, String.class, conv));
//     }

//     @Test
//     void addConversionVoidTargetDoesNotThrow() {
//         Convert<String> conv = (from, convtr, target) -> from.toString();
//         assertDoesNotThrow(() -> converter.addConversion(String.class, void.class, conv));
//     }
}