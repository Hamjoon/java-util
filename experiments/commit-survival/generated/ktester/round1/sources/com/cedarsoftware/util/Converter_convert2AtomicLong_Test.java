package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicLong_Test {

    /**
     * Keep a reference to the original singleton so we can restore it after all tests.
     */
    private static Converter originalInstance;

    /**
     * Mock that will replace the singleton during each test.
     */
    @Mock
    private Converter mockInstance;

    /**
     * Reflective handle to the private static {@code instance} field of {@link Converter}.
     */
    private static Field instanceField;

    @BeforeAll
    static void setupBeforeAll() {
        // Locate the private static field named "instance" in the Converter class.
        instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        // Save the current value so we can restore it later.
        originalInstance = (Converter) instanceField.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Replace the singleton with the Mockito mock for the duration of the test.
        instanceField.set(null, mockInstance);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original singleton after each test to avoid cross‑test pollution.
        instanceField.set(null, originalInstance);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final safety net – ensure the original instance is back.
        instanceField.set(null, originalInstance);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Primitive numeric types
        // truncation toward zero
        Arguments.of(42, 42L), Arguments.of(-7, -7L), Arguments.of(1234567890123L, 1234567890123L), Arguments.of(3.14, 3L), Arguments.of(2.99, 2L), // Wrapper numeric types
        Arguments.of(Integer.valueOf(15), 15L), Arguments.of(Long.valueOf(9876543210L), 9876543210L), Arguments.of(Short.valueOf((short) 8), 8L), Arguments.of(Byte.valueOf((byte) 3), 3L), // BigInteger (fits in long after overflow) – using longValue() which truncates
        Arguments.of(new BigInteger("12345678901234567890"), new BigInteger("12345678901234567890").longValue()), // BigDecimal (fractional part dropped)
        Arguments.of(new BigDecimal("-42.99"), -42L), // String representations
        Arguments.of("12345", 12345L), Arguments.of("-9876", -9876L), Arguments.of("   42   ", 42L), // Atomic source types
        Arguments.of(new AtomicLong(555L), 555L), Arguments.of(new AtomicInteger(77), 77L), Arguments.of(new AtomicBoolean(true), 1L), Arguments.of(new AtomicBoolean(false), 0L), // Boolean primitives and wrappers
        Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L), Arguments.of(Boolean.valueOf(true), 1L), Arguments.of(Boolean.valueOf(false), 0L));
    }

//     private static Stream<Arguments> provideExceptionConversions() {
//         return Stream.of(// Non‑numeric strings
//         Arguments.of("notANumber", NumberFormatException.class), Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("123abc", NumberFormatException.class), Arguments.of("+12 34", NumberFormatException.class), // Unsupported object types
//         Arguments.of(new Object(), IllegalArgumentException.class), Arguments.of(LocalDate.now(), IllegalArgumentException.class), Arguments.of(new ArrayList<Integer>() {
// 
//             {
//                 add(1);
//                 add(2);
//                 add(3);
//             }
//         }, IllegalArgumentException.class), Arguments.of(new HashSet<String>() {
// 
//             {
//                 add("10");
//             }
//         }, IllegalArgumentException.class), Arguments.of('A', IllegalArgumentException.class), // Enum source
//         Arguments.of(TestEnum.ONE, IllegalArgumentException.class), // BigInteger overflow (value > Long.MAX_VALUE)
//         Arguments.of(new BigInteger("9223372036854775808"), IllegalArgumentException.class));
//     }

    @Test
    void testConvert2AtomicLong_NullInput_ReturnsZeroAtomicLong() {
        // GIVEN – no stubbing needed; null should be handled directly
        // WHEN
        AtomicLong result = Converter.convert2AtomicLong(null);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0L, result.get(), "Null input must yield AtomicLong with value 0");
        verifyNoInteractions(mockInstance);
    }

    @Test
    void testConvert2AtomicLong_NonNull_DelegatesToInstance() {
        // GIVEN
        Object input = "12345";
        AtomicLong expected = new AtomicLong(999L);
        when(mockInstance.convert(input, AtomicLong.class)).thenReturn(expected);
        // WHEN
        AtomicLong result = Converter.convert2AtomicLong(input);
        // THEN
        assertSame(expected, result, "Result should be whatever the mock instance returns");
        verify(mockInstance, times(1)).convert(input, AtomicLong.class);
    }

    /**
     * Successful conversions – the method should return an AtomicLong with the expected value.
     */
    @ParameterizedTest(name = "[{index}] convert2AtomicLong({0}) ⇒ {1}")
    @MethodSource("provideSuccessfulConversions")
    void testConvert2AtomicLong_Success(Object input, long expectedValue) {
        // Use the real singleton for these tests.
        instanceField.set(null, originalInstance);
        AtomicLong result = Converter.convert2AtomicLong(input);
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedValue, result.get(), () -> "Converted value mismatch for input: " + input);
    }

    /**
     * Conversions that must throw an exception (NumberFormatException or IllegalArgumentException).
     */
    @ParameterizedTest(name = "[{index}] convert2AtomicLong({0}) throws {1}")
    @MethodSource("provideExceptionConversions")
    void testConvert2AtomicLong_Exceptions(Object input, Class<? extends Throwable> exceptionClass) {
        // Use the real singleton for these tests.
        instanceField.set(null, originalInstance);
        assertThrows(exceptionClass, () -> Converter.convert2AtomicLong(input), () -> "Expected " + exceptionClass.getSimpleName() + " for input: " + input);
    }
}