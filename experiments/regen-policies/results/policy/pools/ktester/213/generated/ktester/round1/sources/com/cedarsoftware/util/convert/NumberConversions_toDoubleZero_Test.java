package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDoubleZero_Test {

    /**
     * A mock {@link Converter} – the implementation of {@code toDoubleZero} does not use it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A generic mock {@link Converter}. The implementation of {@code toDoubleZero}
     * does not use it, but we keep it for the test cases that require a non‑null mock.
     */
    @Mock
    private Converter genericMockConverter;

    /**
     * Supplies the exhaustive list of test cases extracted from the JSON
     * description. The method constructs the appropriate {@code Converter}
     * mock for each scenario.
     */
    static Stream<Arguments> provideToDoubleZeroCases() {
        // Mock that should never be called – will throw if any method is invoked.
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new AssertionError("Converter must not be invoked");
        });
        // Mock that records interactions – we simply verify later that there were none.
        Converter recordingMock = Mockito.mock(Converter.class);
        return Stream.of(// 1. Both arguments null
        arguments(null, null, "Both arguments are null – the method should ignore inputs and always return Double zero."), // 2. Numeric source (Integer) with null converter
        arguments(42, null, "Numeric source value (Integer) provided, but method should still return Double zero."), // 3. String source with null converter
        arguments("123.45", null, "String source value supplied – conversion is not performed, method must return Double zero."), // 4. Date object with null converter
        arguments(new Date(), null, "Date object as source – method should ignore the type and return Double zero."), // 5. Arbitrary Object with null converter
        arguments(new Object(), null, "Arbitrary object as source – still returns Double zero."), // 6. Null source with a generic mock converter
        arguments(null, Mockito.mock(Converter.class), "Converter is provided (mock) but source is null – method does not use the converter and returns Double zero."), // 7. String source with a generic mock converter
        arguments("any", Mockito.mock(Converter.class), "Both parameters are non‑null (string source, mock converter) – method should still return Double zero."), // 8. Boolean source with null converter
        arguments(true, null, "Boolean source value – method must ignore the type and still return Double zero."), // 9. BigDecimal source with null converter
        arguments(new BigDecimal("12345.6789"), null, "BigDecimal source – conversion is not performed; method should always return Double zero."), // 10. BigInteger source with a converter that would throw if invoked
        arguments(new BigInteger("987654321"), throwingMock, "BigInteger source with a converter that would throw an exception if used – verifies that the method never calls the converter."), // 11. AtomicInteger source with a mock that records calls
        arguments(new AtomicInteger(42), recordingMock, "AtomicInteger source together with a mock converter – ensures the method returns zero without interacting with the converter."), // 12. Primitive int array source with null converter
        arguments(new int[] { 1, 2, 3 }, null, "Array of primitive ints as source – method should ignore array contents and return Double zero."), // 13. Empty HashMap source with null converter
        arguments(new HashMap<String, Integer>(), null, "Empty HashMap source – confirms that collection types are also ignored and zero is returned."), // 14. Double.NaN source with null converter
        arguments(Double.NaN, null, "Special double value NaN as source – method must still return the constant Double zero."));
    }

    @Test
    void toDoubleZeroReturnsZeroWhenSourceIsNull() {
        Double result = NumberConversions.toDoubleZero(null, genericMockConverter);
        assertNotNull(result, "Result should never be null");
        assertEquals(0.0, result, "Result should be 0.0 for a null source");
        assertSame(CommonValues.DOUBLE_ZERO, result, "Should return the constant instance");
        Mockito.verifyNoInteractions(genericMockConverter);
    }

    @Test
    void toDoubleZeroReturnsZeroWhenSourceIsString() {
        Double result = NumberConversions.toDoubleZero("123.45", genericMockConverter);
        assertNotNull(result);
        assertEquals(0.0, result);
        assertSame(CommonValues.DOUBLE_ZERO, result);
        Mockito.verifyNoInteractions(genericMockConverter);
    }

    @Test
    void toDoubleZeroReturnsZeroWhenSourceIsNumber() {
        Double result = NumberConversions.toDoubleZero(987, genericMockConverter);
        assertNotNull(result);
        assertEquals(0.0, result);
        assertSame(CommonValues.DOUBLE_ZERO, result);
        Mockito.verifyNoInteractions(genericMockConverter);
    }

    @Test
    void toDoubleZeroReturnsZeroWhenSourceIsComplexObject() {
        Object complex = new Object();
        Double result = NumberConversions.toDoubleZero(complex, genericMockConverter);
        assertNotNull(result);
        assertEquals(0.0, result);
        assertSame(CommonValues.DOUBLE_ZERO, result);
        Mockito.verifyNoInteractions(genericMockConverter);
    }

    @Test
    void toDoubleZeroAlwaysReturnsSameInstance() {
        Double first = NumberConversions.toDoubleZero("any", genericMockConverter);
        Double second = NumberConversions.toDoubleZero(42, genericMockConverter);
        assertSame(first, second, "Method should return the same constant instance each time");
        Mockito.verifyNoInteractions(genericMockConverter);
    }

    /**
     * Parameterized test that iterates over all scenarios described in the
     * supplied JSON test cases. Each case supplies a {@code from} value,
     * a {@code Converter} (null, a generic mock, a mock that throws,
     * or a mock that records calls) and a description used for assertion
     * messages.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToDoubleZeroCases")
    void toDoubleZeroReturnsZeroForAllInputs(Object from, Converter converter, String description) {
        Double result = NumberConversions.toDoubleZero(from, converter);
        assertNotNull(result, description);
        assertEquals(0.0, result, description);
        assertSame(CommonValues.DOUBLE_ZERO, result, description);
        // Verify that the converter (if any) was never used.
        if (converter != null) {
            Mockito.verifyNoInteractions(converter);
        }
    }
}
