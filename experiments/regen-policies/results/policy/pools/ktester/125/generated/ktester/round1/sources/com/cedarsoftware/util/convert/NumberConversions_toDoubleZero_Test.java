package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDoubleZero_Test {

    /**
     * A mock {@link Converter}. The method under test does not use it,
     *  but we provide a mock to satisfy the signature and to verify that
     *  no interaction occurs.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A mock {@link Converter} that throws on any method call.
     *  It is used to ensure {@code toDoubleZero} never invokes the converter.
     */
    private Converter mockConverterThrows;

    /**
     * Simple POJO used for the “custom object” test case.
     */
    private static final class CustomObject {

        private final String customObject;

        CustomObject(String customObject) {
            this.customObject = customObject;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a converter that throws if any method is invoked.
        mockConverterThrows = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the regular mock converter was never interacted with.
        // This ensures that toDoubleZero does not accidentally call any
        // methods on the Converter instance.
        verifyNoInteractions(mockConverter);
    }

    /**
     * Helper that asserts the returned value is exactly the constant zero.
     */
    private void assertReturnedZero(Object source) {
        Double result = NumberConversions.toDoubleZero(source, mockConverter);
        assertNotNull(result, "Result must not be null");
        assertEquals(0.0, result, "Result must be zero");
        // The constant is a Double object; we can also check identity if desired.
        assertSame(CommonValues.DOUBLE_ZERO, result, "Result should be the same instance as CommonValues.DOUBLE_ZERO");
    }

    /**
     * Provides all test cases defined in the JSON specification.
     *
     * @return a stream of arguments: source object, converter, and a description.
     */
    Stream<Arguments> provideToDoubleZeroCases() {
        return Stream.of(// Null source / null converter
        arguments(null, null, "Both arguments are null"), // Primitive / wrapper sources with null converter
        arguments(123, null, "Integer source, null converter"), arguments("45.67", null, "String source, null converter"), arguments(3.14159, null, "Double source, null converter"), arguments(true, null, "Boolean true source, null converter"), arguments(false, null, "Boolean false source, null converter"), // Primitive / wrapper sources with a non‑null mock converter
        arguments(100, mockConverter, "Integer source, mock converter"), arguments(null, mockConverter, "Null source, mock converter"), arguments(false, mockConverter, "Boolean false source, mock converter"), // Various complex objects
        arguments(new CustomObject("example"), null, "Custom object source"), arguments(new BigDecimal("12345.6789"), null, "BigDecimal source"), arguments(new BigInteger("9876543210"), null, "BigInteger source"), arguments(new AtomicInteger(5), null, "AtomicInteger source"), arguments(new AtomicLong(10L), null, "AtomicLong source"), arguments(new AtomicBoolean(true), null, "AtomicBoolean source"), arguments(new Date(0L), null, "Date epoch source"), arguments(Calendar.getInstance(), null, "Calendar instance source"), arguments(LocalDate.now(), null, "LocalDate source"), arguments(LocalDateTime.now(), null, "LocalDateTime source"), arguments(Instant.now(), null, "Instant source"), arguments(Double.NaN, null, "Double.NaN source"), arguments(Double.POSITIVE_INFINITY, null, "Double.POSITIVE_INFINITY source"), arguments(new int[] { 1, 2, 3 }, null, "int[] array source"), arguments(Arrays.asList("a", "b", "c"), null, "List<String> source"), // Converter that would throw if invoked – must never be called
        arguments("any", mockConverterThrows, "Converter throws if invoked"));
    }

    @Test
    void toDoubleZero_WithNullSource_ReturnsZero() {
        assertReturnedZero(null);
    }

    @Test
    void toDoubleZero_WithNumericSource_ReturnsZero() {
        assertReturnedZero(123);
        assertReturnedZero(45.67);
        assertReturnedZero(Long.MAX_VALUE);
        assertReturnedZero(new java.math.BigDecimal("99.99"));
    }

    @Test
    void toDoubleZero_WithStringSource_ReturnsZero() {
        assertReturnedZero("123.45");
        assertReturnedZero("not a number");
    }

    @Test
    void toDoubleZero_WithComplexObject_ReturnsZero() {
        assertReturnedZero(new java.util.Date());
        assertReturnedZero(java.time.LocalDate.now());
        assertReturnedZero(java.util.Collections.emptyList());
    }

    /**
     * Executes the method under test for every supplied input and verifies
     * that the constant {@link CommonValues#DOUBLE_ZERO} is returned.
     *
     * @param source      the {@code from} argument passed to {@code toDoubleZero}
     * @param converter   the {@code Converter} argument (may be {@code null})
     * @param description a short description used as the display name
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToDoubleZeroCases")
    void toDoubleZero_ReturnsConstantZero(Object source, Converter converter, String description) {
        Double result = NumberConversions.toDoubleZero(source, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(0.0, result, "Result must be zero");
        // The method should return the shared constant instance.
        assertSame(CommonValues.DOUBLE_ZERO, result, "Result should be the same instance as CommonValues.DOUBLE_ZERO");
    }
}
