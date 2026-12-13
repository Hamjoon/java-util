package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toByte_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field)
        MockitoAnnotations.openMocks(this);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Basic range values
        Arguments.of((byte) 127, (byte) 127, "Maximum positive byte value is returned unchanged."), Arguments.of((byte) -128, (byte) -128, "Minimum negative byte value is returned unchanged."), // Integer overflow truncation
        Arguments.of(Integer.valueOf(200), (byte) -56, "Integer value larger than 127 is truncated to a signed byte (200 → -56)."), Arguments.of(Long.valueOf(-300L), (byte) -44, "Negative long value is truncated to a signed byte (-300 → -44)."), // Floating‑point truncation toward zero
        Arguments.of(Double.valueOf(12.9), (byte) 12, "Floating‑point values are truncated toward zero before byte conversion."), Arguments.of(Float.valueOf(-5.5f), (byte) -5, "Negative float value is truncated toward zero."), // BigInteger / BigDecimal handling
        Arguments.of(new BigInteger("1025"), (byte) 1, "BigInteger is treated as a Number; low‑order byte of 1025 is 1."), Arguments.of(new BigDecimal("255.99"), (byte) -1, "BigDecimal is truncated to 255, which as a signed byte equals -1."), // Zero and wrap‑around cases
        Arguments.of(Byte.valueOf((byte) 0), (byte) 0, "Zero byte value should be returned unchanged."), Arguments.of(Short.valueOf((short) 256), (byte) 0, "Short value equal to 256 wraps to 0 when converted to byte."), Arguments.of(Integer.valueOf(Integer.MAX_VALUE), (byte) -1, "Integer.MAX_VALUE truncates to 255 → -1."), Arguments.of(Integer.valueOf(Integer.MIN_VALUE), (byte) 0, "Integer.MIN_VALUE maps to byte 0 after overflow."), Arguments.of(Long.valueOf(Long.MAX_VALUE), (byte) -1, "Long.MAX_VALUE wraps to -1 as a signed byte."), Arguments.of(Long.valueOf(Long.MIN_VALUE), (byte) 0, "Long.MIN_VALUE maps to byte 0 after overflow."), // Edge double values
        Arguments.of(Double.valueOf(127.999), (byte) 127, "Double just below 128 truncates toward zero to 127."), Arguments.of(Double.valueOf(-128.999), (byte) -128, "Double just below -128 truncates toward zero to -128."), Arguments.of(Double.valueOf(128.0), (byte) -128, "Double 128 truncates to 128, which overflows to -128 as a byte."), // Float special values
        Arguments.of(Float.NaN, (byte) 0, "Float.NaN converts to 0 after casting to byte."), Arguments.of(Float.POSITIVE_INFINITY, (byte) -1, "Positive infinity becomes Integer.MAX_VALUE when cast, resulting in byte -1."), Arguments.of(Float.NEGATIVE_INFINITY, (byte) 0, "Negative infinity becomes Integer.MIN_VALUE when cast, resulting in byte 0."), // Atomic wrappers
        Arguments.of(new AtomicInteger(130), (byte) -126, "AtomicInteger 130 overflows to -126 as a signed byte."), Arguments.of(new AtomicLong(-130L), (byte) 126, "AtomicLong -130 overflows to 126 as a signed byte."), // Custom Number subclass overriding byteValue()
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }

            @Override
            public byte byteValue() {
                return 42;
            }
        }, (byte) 42, "Custom Number subclass overrides byteValue to return 42."), // Negative BigInteger / BigDecimal edge cases
        Arguments.of(new BigInteger("-1025"), (byte) -1, "Negative BigInteger -1025 wraps to -1 as a signed byte."), Arguments.of(new BigDecimal("-255.99"), (byte) 1, "Negative BigDecimal truncates to -255, which wraps to byte value 1."), // Non‑null Converter should be ignored
        Arguments.of(Integer.valueOf(100), (byte) 100, "Method ignores non‑null Converter; normal conversion of Integer 100 yields 100."));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Null source
        Arguments.of(null, NullPointerException.class, "Passing a null source object should raise NPE because the method attempts to cast it to Number."), // Non‑Number source
        Arguments.of("123", ClassCastException.class, "A non‑Number object (String) causes a ClassCastException when cast to Number."), // Custom Number that throws IllegalArgumentException from byteValue()
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }

            @Override
            public byte byteValue() {
                throw new IllegalArgumentException("bad");
            }
        }, IllegalArgumentException.class, "A custom Number subclass throws IllegalArgumentException from its byteValue(); the toByte method should propagate this exception."), // Custom Number that throws NullPointerException from byteValue()
        Arguments.of(new Number() {

            @Override
            public int intValue() {
                return 0;
            }

            @Override
            public long longValue() {
                return 0L;
            }

            @Override
            public float floatValue() {
                return 0f;
            }

            @Override
            public double doubleValue() {
                return 0d;
            }

            @Override
            public byte byteValue() {
                throw new NullPointerException("null inside byteValue");
            }
        }, NullPointerException.class, "A custom Number subclass throws NullPointerException from its byteValue(); the toByte method should not catch it and let it propagate."));
    }

    @Test
    void toByte_returnsByteValue_forAllNumberSubtypes() {
        // Byte
        assertEquals((byte) 5, NumberConversions.toByte(Byte.valueOf((byte) 5), mockConverter));
        // Short (value within byte range)
        assertEquals((byte) 12, NumberConversions.toByte(Short.valueOf((short) 12), mockConverter));
        // Integer (value within byte range)
        assertEquals((byte) -7, NumberConversions.toByte(Integer.valueOf(-7), mockConverter));
        // Long (value within byte range)
        assertEquals((byte) 127, NumberConversions.toByte(Long.valueOf(127L), mockConverter));
        // Float (value within byte range)
        assertEquals((byte) 3, NumberConversions.toByte(Float.valueOf(3.9f), mockConverter));
        // Double (value within byte range)
        assertEquals((byte) -128, NumberConversions.toByte(Double.valueOf(-128.5), mockConverter));
        // BigInteger (value within byte range)
        assertEquals((byte) 0, NumberConversions.toByte(new java.math.BigInteger("0"), mockConverter));
        // BigDecimal (value within byte range)
        assertEquals((byte) 42, NumberConversions.toByte(new java.math.BigDecimal("42.99"), mockConverter));
    }

    @Test
    void toByte_truncatesHigherOrderBits_likeNumber_byteValue() {
        // Values outside the -128..127 range are truncated by byteValue()
        // 256 -> 0
        assertEquals((byte) (256), NumberConversions.toByte(Integer.valueOf(256), mockConverter));
        // -129 -> 127
        assertEquals((byte) (-129), NumberConversions.toByte(Integer.valueOf(-129), mockConverter));
    }

    @Test
    void toByte_throwsClassCastException_whenSourceIsNotNumber() {
        Object notANumber = "not a number";
        assertThrows(ClassCastException.class, () -> NumberConversions.toByte(notANumber, mockConverter));
    }

    @Test
    void toByte_throwsNullPointerException_whenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toByte(null, mockConverter));
    }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (expected byte result)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSuccessfulConversions")
    void toByte_returnsExpectedValue(Object from, byte expected, String description) {
        // The method ignores the converter, so we can safely pass the mock.
        byte actual = NumberConversions.toByte(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Exception test cases (expected to propagate)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideExceptionCases")
    void toByte_propagatesException(Object from, Class<? extends Throwable> expectedException, String description) {
        // Use null converter for these cases – the converter is irrelevant.
        assertThrows(expectedException, () -> NumberConversions.toByte(from, null), description);
    }
}
