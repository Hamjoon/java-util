package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isBigIntegerNotZero_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito context to release any resources.
        mocks.close();
    }

    /**
     * Provides a stream of arguments: the {@code BigInteger} value, the {@code Converter}
     * to pass (null in these cases because the method ignores it), and the expected boolean
     * result.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideBigIntegerValues() {
        return Stream.of(// zero
        arguments(BigInteger.ZERO, null, false), // positive non‑zero
        arguments(BigInteger.ONE, null, true), // negative non‑zero
        arguments(new BigInteger("-5"), null, true), // > Long.MAX_VALUE
        arguments(new BigInteger("9223372036854775808"), null, true));
    }

    @Test
    @DisplayName("Non‑zero BigInteger should return true")
    void testIsBigIntegerNotZero_WithNonZeroValue_ReturnsTrue() {
        // given
        BigInteger nonZero = new BigInteger("12345678901234567890");
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(nonZero, mockConverter);
        // then
        assertTrue(result, "Expected true for a non‑zero BigInteger");
    }

    @Test
    @DisplayName("Zero BigInteger should return false")
    void testIsBigIntegerNotZero_WithZeroValue_ReturnsFalse() {
        // given
        BigInteger zero = BigInteger.ZERO;
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(zero, mockConverter);
        // then
        assertFalse(result, "Expected false for BigInteger.ZERO");
    }

    @Test
    @DisplayName("Null argument should throw NullPointerException")
    void testIsBigIntegerNotZero_WithNull_ThrowsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> NumberConversions.isBigIntegerNotZero(nullObj, mockConverter), "Expected NullPointerException when 'from' is null");
    }

    @ParameterizedTest(name = "[{index}] from={0}, expected={2}")
    @MethodSource("provideBigIntegerValues")
    @DisplayName("Various BigInteger values should return the expected boolean")
    void testIsBigIntegerNotZero_VariousValues(BigInteger from, Converter converter, boolean expected) {
        // when
        boolean result = NumberConversions.isBigIntegerNotZero(from, converter);
        // then
        assertEquals(expected, result, () -> String.format("Expected %s for input %s", expected, from));
    }

    @Test
    @DisplayName("Wrong type for 'from' should throw ClassCastException")
    void testIsBigIntegerNotZero_WithWrongType_ThrowsClassCastException() {
        // given: an Integer instead of a BigInteger
        Integer notABigInteger = 5;
        // when / then
        assertThrows(ClassCastException.class, () -> NumberConversions.isBigIntegerNotZero(notABigInteger, mockConverter), "Expected ClassCastException when 'from' is not a BigInteger");
    }

    @Test
    @DisplayName("Method should ignore a non‑null Converter and still return true for non‑zero")
    void testIsBigIntegerNotZero_WithNonNullConverter_ReturnsTrue() {
        // given
        BigInteger value = new BigInteger("123");
        // when
        // mockConverter is non‑null
        boolean result = NumberConversions.isBigIntegerNotZero(value, mockConverter);
        // then
        assertTrue(result, "Expected true when a non‑null Converter is supplied and value is non‑zero");
    }
}
