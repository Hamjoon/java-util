package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AtomicIntegerConversions_toAtomicInteger_Test {

    @Mock
    Converter // not used by the method, but required for the signature
    mockConverter;

    private AtomicInteger source;

    @BeforeEach
    void setupBeforeEach() {
        // Given – initialise a source AtomicInteger for each test
        source = new AtomicInteger(42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        source = null;
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(arguments(new AtomicInteger(0), 0), arguments(new AtomicInteger(42), 42), arguments(new AtomicInteger(-7), -7));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(arguments(Integer.valueOf(10)), arguments("some string"));
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(arguments(new AtomicInteger(Integer.MAX_VALUE), Integer.MAX_VALUE), arguments(new AtomicInteger(Integer.MIN_VALUE), Integer.MIN_VALUE));
    }

    @Test
    void toAtomicInteger_returnsNewAtomicIntegerWithSameValue() {
        // When
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);
        // Then
        assertNotNull(result, "Result should not be null");
        assertEquals(source.intValue(), result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(source, result, "Result should be a new instance, not the original AtomicInteger");
    }

    @Test
    void toAtomicInteger_throwsClassCastException_whenSourceIsNotAtomicInteger() {
        // Given a non‑AtomicInteger object
        Object notAnAtomicInteger = "not an atomic integer";
        // When / Then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(notAnAtomicInteger, mockConverter), "Method should throw ClassCastException when the source object is not an AtomicInteger");
    }

    @Test
    void toAtomicInteger_throwsNullPointerException_whenSourceIsNull() {
        // When / Then
        assertThrows(NullPointerException.class, () -> AtomicIntegerConversions.toAtomicInteger(null, null), "Passing a null `from` argument should cause a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidSourceProvider")
    void toAtomicInteger_throwsClassCastException_whenSourceIsInvalid(Object invalidSource) {
        // When / Then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(invalidSource, null), "Method should throw ClassCastException when the source object is not an AtomicInteger");
    }

    @ParameterizedTest(name = "[{index}] from={0} expects={1}")
    @MethodSource("boundaryValuesProvider")
    void toAtomicInteger_handlesBoundaryValuesCorrectly(AtomicInteger input, int expected) {
        // When
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(input, null);
        // Then
        assertEquals(expected, result.intValue(), "Boundary value should be preserved");
        assertNotSame(input, result, "Result must be a new instance even for boundary values");
    }

    @Test
    void toAtomicInteger_ignoresNonNullConverter_argument() {
        // Given a non‑null mock converter (already injected by Mockito)
        AtomicInteger input = new AtomicInteger(123);
        // When
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(input, mockConverter);
        // Then
        assertNotNull(result, "Result should not be null");
        assertEquals(123, result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(input, result, "Result should be a new instance, not the original AtomicInteger");
    }

    @Test
    void toAtomicInteger_returnsNewAtomicIntegerWithSameValue_existing() {
        // When
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);
        // Then
        assertNotNull(result, "Result should not be null");
        assertEquals(source.intValue(), result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(source, result, "Result should be a new instance, not the original AtomicInteger");
    }

    @Test
    void toAtomicInteger_throwsClassCastException_whenSourceIsNotAtomicInteger_existing() {
        // Given a non‑AtomicInteger object
        Object notAnAtomicInteger = "not an atomic integer";
        // When / Then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(notAnAtomicInteger, mockConverter), "Method should throw ClassCastException when the source object is not an AtomicInteger");
    }
}
