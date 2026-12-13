package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_addConversion_Test {

    /**
     * The class under test.
     */
    private Converter converter;

    /**
     * Mocked options – we only need the overrides map to be empty.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * A generic conversion function used in the tests.
     */
    @Mock
    private Convert<Object> mockConvert;

    /**
     * Simple holder for parameterised test data.
     */
    private static class AddConversionParam {

        final Class<?> source;

        final Class<?> target;

        final Convert<?> conversion;

        // null if we expect no previous entry
        final Convert<?> expectedPrevious;

        final String description;

        AddConversionParam(Class<?> source, Class<?> target, Convert<?> conversion, Convert<?> expectedPrevious, String description) {
            this.source = source;
            this.target = target;
            this.conversion = conversion;
            this.expectedPrevious = expectedPrevious;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor copies any user overrides from the options.
        // We provide an empty map so the internal USER_DB starts empty.
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> emptyOverrides = new HashMap<>();
        when(mockOptions.getConverterOverrides()).thenReturn(emptyOverrides);
        // Create a fresh Converter instance for each test.
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks so that interactions from one test do not affect another.
        reset(mockOptions, mockConvert);
    }

    /**
     * Provides a stream of parameters for the “first insertion returns null” cases.
     */
    private static Stream<AddConversionParam> firstInsertionProvider() {
        // Create distinct mock Convert instances for each case
        Convert<Object> dummyConvertStringToInt = mock(Convert.class);
        Convert<Object> dummyConvertIntToLong = mock(Convert.class);
        Convert<Object> dummyConvertDoubleToPrimitive = mock(Convert.class);
        Convert<Object> dummyConvertArrayToList = mock(Convert.class);
        Convert<Object> dummyConvertIntegerToInt = mock(Convert.class);
        Convert<Object> lambdaConvertObjectToString = (from, conv) -> "lambda";
        return Stream.of(new AddConversionParam(String.class, Integer.class, dummyConvertStringToInt, null, "String → Integer (first entry)"), new AddConversionParam(int.class, Long.class, dummyConvertIntToLong, null, "int (primitive) → Long (wrapper)"), new AddConversionParam(Double.class, double.class, dummyConvertDoubleToPrimitive, null, "Double → double (primitive)"), new AddConversionParam(String[].class, List.class, dummyConvertArrayToList, null, "String[] → List (array source)"), new AddConversionParam(Integer.class, int.class, dummyConvertIntegerToInt, null, "Integer → int (primitive target)"), new AddConversionParam(Object.class, String.class, lambdaConvertObjectToString, null, "Object → String (lambda conversion)"));
    }

    /**
     * Creates a simple dummy instance appropriate for the supplied class.
     */
    private Object createDummyInputFor(Class<?> cls) {
        if (cls == String.class)
            return "dummy";
        if (cls == Integer.class || cls == int.class)
            return 42;
        if (cls == Long.class || cls == long.class)
            return 42L;
        if (cls == Double.class || cls == double.class)
            return 3.14;
        if (cls == String[].class)
            return new String[] { "a", "b" };
        if (cls == Object.class)
            return new Object();
        // Fallback – use null (convert() will return null for most types)
        return null;
    }

    @Test
    void addConversionStoresAndReturnsPrevious() {
        // GIVEN – a conversion from String to Integer using a mocked Convert
        when(mockConvert.convert("123", converter)).thenReturn(123);
        // WHEN – the conversion is added for the first time
        Convert<?> previous = converter.addConversion(String.class, Integer.class, mockConvert);
        // THEN – there was no previous conversion and the new one works
        assertNull(previous, "First addition should return null (no previous conversion).");
        Integer result = converter.convert("123", Integer.class);
        assertEquals(123, result);
        verify(mockConvert, times(1)).convert("123", converter);
    }

    @Test
    void addConversionReplacesExistingAndReturnsOld() {
        // GIVEN – an initial conversion and a second conversion for the same pair
        when(mockConvert.convert("first", converter)).thenReturn(1);
        Convert<?> first = converter.addConversion(String.class, Integer.class, mockConvert);
        assertNull(first);
        @SuppressWarnings("unchecked")
        Convert<Object> secondMock = mock(Convert.class);
        when(secondMock.convert("second", converter)).thenReturn(2);
        // WHEN – we add a second conversion for the same source/target
        Convert<?> previous = converter.addConversion(String.class, Integer.class, secondMock);
        // THEN – the previous conversion is returned and the new one is used
        assertSame(mockConvert, previous, "The previous conversion should be returned.");
        Integer result = converter.convert("second", Integer.class);
        assertEquals(2, result);
        verify(secondMock, times(1)).convert("second", converter);
        // The old conversion must no longer be invoked.
        verifyNoInteractions(mockConvert);
    }

    @Test
    void addConversionNormalisesPrimitiveTypes() {
        // GIVEN – a conversion where the target type is a primitive (int)
        @SuppressWarnings("unchecked")
        Convert<Object> intMock = mock(Convert.class);
        when(intMock.convert(42, converter)).thenReturn(42);
        // Note: source is Integer (wrapper), target is int (primitive)
        // The method under test should normalise both to wrappers.
        converter.addConversion(Integer.class, int.class, intMock);
        // WHEN – we convert an Integer to the primitive int type
        int result = converter.convert(42, int.class);
        // THEN – the conversion function is invoked and the result matches
        assertEquals(42, result);
        verify(intMock, times(1)).convert(42, converter);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("firstInsertionProvider")
    void addConversion_FirstInsertion_ReturnsNull(AddConversionParam param) {
        // WHEN
        Convert<?> previous = converter.addConversion(param.source, param.target, param.conversion);
        // THEN
        assertNull(previous, "Expected null because this is the first mapping for the pair.");
        // Verify that the conversion is actually used by the convert() API.
        // For the lambda case we know the result; for mocks we simply verify interaction.
        if (param.conversion instanceof Convert) {
            // Prepare a dummy input value that matches the source type.
            Object dummyInput = createDummyInputFor(param.source);
            // Stub the mock if it is a Mockito mock.
            if (Mockito.mockingDetails(param.conversion).isMock()) {
                when(((Convert<Object>) param.conversion).convert(dummyInput, converter)).thenReturn(dummyInput);
            }
            Object result = converter.convert(dummyInput, param.target);
            // For the lambda we expect the hard‑coded string.
            if (!Mockito.mockingDetails(param.conversion).isMock()) {
                assertEquals("lambda", result);
            } else {
                // For mocks we just ensure the mock was called.
                verify((Convert<Object>) param.conversion, times(1)).convert(dummyInput, converter);
            }
        }
    }

    @Test
    void addConversion_ReplacesExisting_ReturnsPrevious() {
        // GIVEN – first conversion
        Convert<Object> first = mock(Convert.class);
        // No stubbing needed – the first conversion will be replaced before it is ever used.
        converter.addConversion(String.class, Integer.class, first);
        // AND – second conversion
        Convert<Object> second = mock(Convert.class);
        when(second.convert("value", converter)).thenReturn(2);
        // WHEN – we add the second conversion for the same pair
        Convert<?> previous = converter.addConversion(String.class, Integer.class, second);
        // THEN – the previous conversion is returned and the new one is used
        assertSame(first, previous, "Previous conversion should be returned.");
        Integer result = converter.convert("value", Integer.class);
        assertEquals(2, result);
        verify(second, times(1)).convert("value", converter);
        verifyNoInteractions(first);
    }

    @Test
    void addConversion_NullConversionFunction_StoredAndReturnsPrevious() {
        // GIVEN – an existing conversion for String → Integer
        Convert<Object> existing = mock(Convert.class);
        when(existing.convert("x", converter)).thenReturn(10);
        converter.addConversion(String.class, Integer.class, existing);
        // WHEN – we attempt to add a null conversion function for the same pair
        // THEN – a NullPointerException is expected (the API does not accept null functions)
        assertThrows(NullPointerException.class, () -> converter.addConversion(String.class, Integer.class, null), "Adding a null conversion function should throw NPE.");
    }

    @Test
    void addConversion_NullSource_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> converter.addConversion(null, String.class, mockConvert), "Passing a null source class should result in NPE.");
    }

    @Test
    void addConversion_NullTarget_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> converter.addConversion(String.class, null, mockConvert), "Passing a null target class should result in NPE.");
    }

    @Test
    void addConversion_BothPrimitives_NormalisedToWrappers() {
        Convert<Object> conversion = mock(Convert.class);
        when(conversion.convert(5, converter)).thenReturn(5L);
        Convert<?> previous = converter.addConversion(int.class, long.class, conversion);
        assertNull(previous, "First insertion should return null.");
        Long result = converter.convert(5, long.class);
        assertEquals(5L, result);
        verify(conversion, times(1)).convert(5, converter);
    }

    @Test
    void addConversion_SameSourceAndTarget_StoredCorrectly() {
        Convert<Object> identity = mock(Convert.class);
        when(identity.convert("same", converter)).thenReturn("same");
        Convert<?> previous = converter.addConversion(String.class, String.class, identity);
        assertNull(previous, "First insertion for identical source/target should return null.");
        String result = converter.convert("same", String.class);
        assertEquals("same", result);
        verify(identity, times(1)).convert("same", converter);
    }

    @Test
    void addConversion_LambdaConversionFunction_StoredAndUsed() {
        // Lambda implementing Convert – returns a constant string.
        Convert<Object> lambda = (from, conv) -> "lambdaResult";
        Convert<?> previous = converter.addConversion(Object.class, String.class, lambda);
        assertNull(previous, "First insertion should return null.");
        String result = converter.convert(new Object(), String.class);
        assertEquals("lambdaResult", result);
    }
}
