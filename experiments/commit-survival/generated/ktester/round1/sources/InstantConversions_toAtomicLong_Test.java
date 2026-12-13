package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toAtomicLong_Test {

    /**
     * Mocked Converter that will be supplied to the method under test.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates and injects the mock automatically.
        // Reset any previous interactions to guarantee a clean state.
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred with the mock.
        verifyNoMoreInteractions(mockConverter);
    }

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(// Long value
        Arguments.of(123L, 123L), // Integer (auto‑widened)
        Arguments.of(Integer.valueOf(45), 45L), // BigDecimal (fractional part truncated)
        Arguments.of(new BigDecimal("9876.54"), 9876L), // BigInteger (direct conversion)
        Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L));
    }

    @Test
    void toAtomicLong_WithNumericString_ReturnsCorrectAtomicLong() {
        // GIVEN
        String source = "12345";
        long expected = 12_345L;
        // Stub the Converter so that any call to convert(..., Long.class) returns the expected long.
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expected);
        // WHEN
        AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(expected, result.get(), "AtomicLong should contain the converted long value");
        // Verify that the converter was used exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    @Test
    void toAtomicLong_WithNullInput_ReturnsAtomicLongWithZero() {
        // GIVEN
        Object source = null;
        long expected = 0L;
        // Stub the Converter for a null source – the conversion logic should still be called.
        when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(expected);
        // WHEN
        AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null even for null input");
        assertEquals(expected, result.get(), "AtomicLong should contain zero for null input");
        verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
    }

    @Test
    void toAtomicLong_WithInstant_ReturnsCorrectAtomicLong() {
        // GIVEN
        java.time.Instant source = java.time.Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
        long expected = source.toEpochMilli();
        // The internal toLong implementation for Instant likely converts it to epoch milliseconds.
        // We stub the converter accordingly.
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expected);
        // WHEN
        AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.get());
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Valid conversions – primitive and wrapper numbers, {@link BigDecimal},
     * and {@link BigInteger}. No {@link Converter} is required for these
     * types, so we pass {@code null}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → AtomicLong({1})")
    @MethodSource("validNumericProvider")
    void toAtomicLong_ValidNumericConversions(Object from, long expected) {
        // WHEN
        AtomicLong result = InstantConversions.toAtomicLong(from, null);
        // THEN
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong should contain the expected long value for input: " + from);
    }

    @Test
    void toAtomicLong_NullInputWithoutConverter_ThrowsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toAtomicLong(source, null), "A null source with no converter should raise NullPointerException");
    }

    @Test
    void toAtomicLong_EmptyString_ThrowsIllegalArgumentException() {
        // GIVEN
        String source = "";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(source, null), "An empty string cannot be parsed to a number");
    }

    @Test
    void toAtomicLong_NonNumericString_ThrowsNumberFormatException() {
        // GIVEN
        String source = "12abc";
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> InstantConversions.toAtomicLong(source, null), "A non‑numeric string should cause NumberFormatException");
    }

    @Test
    void toAtomicLong_UnsupportedObject_ThrowsIllegalArgumentException() {
        // GIVEN
        Object source = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(source, null), "An unsupported object type should raise IllegalArgumentException");
    }

    @Test
    void toAtomicLong_BigIntegerOverflow_ThrowsArithmeticException() {
        // GIVEN
        // Value = Long.MAX_VALUE + 1
        BigInteger overflow = new BigInteger("9223372036854775808");
        // WHEN / THEN
        assertThrows(ArithmeticException.class, () -> InstantConversions.toAtomicLong(overflow, null), "Overflowing BigInteger should raise ArithmeticException");
    }

    @Test
    void toAtomicLong_LocalDateTimeWithoutConverter_ThrowsNullPointerException() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2020, 1, 1, 0, 0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toAtomicLong(source, null), "LocalDateTime requires a Converter; null should cause NPE");
    }

    @Test
    void toAtomicLong_BlankString_ThrowsIllegalArgumentException() {
        // GIVEN
        String source = "   ";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(source, null), "A whitespace‑only string should raise IllegalArgumentException");
    }

    @Test
    void toAtomicLong_WithNumericString_UsesConverterAndWrapsResult() {
        // GIVEN
        String source = "12345";
        long expected = 12_345L;
        // Stub the mock Converter to return the expected long when asked to convert to Long.class.
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expected);
        // WHEN
        AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(expected, result.get(), "AtomicLong should contain the converted long value");
        // Verify interaction with the mock.
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }
}
