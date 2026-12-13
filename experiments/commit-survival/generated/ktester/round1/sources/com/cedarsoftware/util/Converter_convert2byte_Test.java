package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2byte_Test {

    /**
     * Holds the original singleton instance so it can be restored after the test suite.
     */
    private static Converter originalInstance;

    /**
     * Mock that will stand in for {@link Converter#instance} during the delegation test.
     */
    private Converter mockInstance;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original singleton so we can put it back later.
//         originalInstance = Converter.instance;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test (helps avoid cross‑test interference).
        mockInstance = mock(Converter.class);
        // Replace the static singleton with our mock.
//         Converter.instance = mockInstance;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on the mock to keep each test independent.
        if (mockInstance != null) {
            reset(mockInstance);
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original singleton instance so other test classes are not affected.
//         Converter.instance = originalInstance;
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return // Integer within range
//         Stream.// Integer within range
//         of(// Integer overflow
//         Arguments.of(5, (byte) 5, "Convert Integer 5 → 5"), // Double with no fractional part
//         Arguments.of(200, (byte) -56, "Convert Integer 200 → -56 (overflow)"), // Numeric String
//         Arguments.of(123.0, (byte) 123, "Convert Double 123.0 → 123"), // Minimum byte value as String
//         Arguments.of("42", (byte) 42, "Convert String \"42\" → 42"), // Overflowing String
//         Arguments.of("-128", (byte) -128, "Convert String \"-128\" → -128"), // Boolean true
//         Arguments.of("256", (byte) 0, "Convert String \"256\" → 0 (overflow)"), // Boolean false
//         Arguments.of(true, (byte) 1, "Convert Boolean true → 1"), // Maximum positive byte value
//         Arguments.of(false, (byte) 0, "Convert Boolean false → 0"), // Integer just below minimum byte value (overflow)
//         Arguments.of(127, (byte) 127, "Convert Integer 127 → 127"), // Short overflow
//         Arguments.of(-129, (byte) 127, "Convert Integer -129 → 127 (overflow)"), // Long overflow
//         Arguments.of(Short.valueOf((short) 200), (byte) -56, "Convert Short 200 → -56 (overflow)"), // Float with fraction
//         Arguments.of(Long.valueOf(130L), (byte) -126, "Convert Long 130 → -126 (overflow)"), // BigDecimal with fraction
//         Arguments.of(Float.valueOf(123.9f), (byte) 123, "Convert Float 123.9f → 123"), // BigDecimal overflow
//         Arguments.of(new BigDecimal("123.456"), (byte) 123, "Convert BigDecimal 123.456 → 123"), // BigInteger overflow
//         Arguments.of(new BigDecimal("300"), (byte) 44, "Convert BigDecimal 300 → 44 (overflow)"), // String with whitespace
//         Arguments.of(new BigInteger("500"), (byte) -12, "Convert BigInteger 500 → -12 (overflow)"), // String with explicit plus sign
//         Arguments.of("   77   ", (byte) 77, "Convert String \"   77   \" → 77 (trimmed)"), // Special floating values – NaN
//         Arguments.of("+15", (byte) 15, "Convert String \"+15\" → 15"), // Positive infinity
//         Arguments.of(Double.NaN, (byte) 0, "Convert Double.NaN → 0"), // Negative infinity
//         Arguments.of(Double.POSITIVE_INFINITY, (byte) 0, "Convert Double.POSITIVE_INFINITY → 0"), // AtomicInteger overflow
//         Arguments.of(Double.NEGATIVE_INFINITY, (byte) 0, "Convert Double.NEGATIVE_INFINITY → 0"), // AtomicLong overflow
//         Arguments.of(new AtomicInteger(250), (byte) -6, "Convert AtomicInteger 250 → -6 (overflow)"), // AtomicBoolean true
//         Arguments.of(new AtomicLong(130L), (byte) -126, "Convert AtomicLong 130 → -126 (overflow)"), // AtomicBoolean false
//         Arguments.of(new AtomicBoolean(true), (byte) 1, "Convert AtomicBoolean true → 1"), // Byte wrapper
//         Arguments.of(new AtomicBoolean(false), (byte) 0, "Convert AtomicBoolean false → 0"), // Character 'A'
//         Arguments.of(Byte.valueOf((byte) -100), (byte) -100, "Convert Byte wrapper -100 → -100"), // Character 0xFF (255) overflow
//         Arguments.of('A', (byte) 65, "Convert char 'A' → 65"), Arguments.of('\u00FF', (byte) -1, "Convert char '\\u00FF' → -1 (overflow)"));
//     }

    @Test
    void convert2byte_NullInput_ReturnsZero() {
        // GIVEN: a null argument
        Object input = null;
        // WHEN: the static conversion method is invoked
        byte result = Converter.convert2byte(input);
        // THEN: the logical zero for the primitive byte is returned
        assertEquals((byte) 0, result, "convert2byte(null) should return 0");
        // No interaction with the mock instance should have occurred.
        verifyNoInteractions(mockInstance);
    }

    @Test
    void convert2byte_NonNullInput_DelegatesToInstanceConvert() {
        // GIVEN: a non‑null source object and a stubbed conversion result
        Object input = "123";
        byte expected = (byte) 42;
        when(mockInstance.convert(input, byte.class)).thenReturn(expected);
        // WHEN: the static conversion method is called
        byte actual = Converter.convert2byte(input);
        // THEN: the result matches the stubbed value
        assertEquals(expected, actual, "convert2byte should return the value supplied by instance.convert");
        // AND: the mock instance was called exactly once with the correct arguments
        verify(mockInstance, times(1)).convert(input, byte.class);
        verifyNoMoreInteractions(mockInstance);
    }
}