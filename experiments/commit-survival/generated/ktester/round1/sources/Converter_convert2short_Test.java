package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert2short_Test {

    /**
     * Holds the original static {@code Converter.instance} so it can be restored after each test.
     */
    private Converter originalInstance;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the real singleton instance before we possibly replace it with a mock.
//         originalInstance = Converter.instance;
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original singleton to avoid side‑effects on other tests.
//         Converter.instance = originalInstance;
    }

    /**
     * Supplies all conversion scenarios extracted from the JSON test definition.
     */
    private static Stream<Arguments> provideConvert2shortCases() {
        return Stream.of(// -----------------------------------------------------------------
        // Null handling (already covered by a dedicated test, but kept for completeness)
        Arguments.of("null handling – null input returns 0", null, (short) 0), // -----------------------------------------------------------------
        // Numeric primitives
        Arguments.of("numeric primitive – Integer within range", 123, (short) 123), Arguments.of("numeric primitive – Integer == Short.MAX_VALUE", 32767, (short) 32767), Arguments.of("numeric primitive – Integer == Short.MIN_VALUE", -32768, (short) -32768), Arguments.of("numeric primitive – Integer just above Short.MAX_VALUE (wrap)", 32768, (short) -32768), Arguments.of("numeric primitive – Integer just below Short.MIN_VALUE (wrap)", -32769, (short) 32767), Arguments.of("numeric primitive – Double with fraction (truncation)", 123.456, (short) 123), Arguments.of("numeric primitive – Double close to next integer (truncation)", 123.999, (short) 123), // -----------------------------------------------------------------
        // Boxed numeric types
        Arguments.of("boxed – Byte wrapper", Byte.valueOf((byte) 42), (short) 42), Arguments.of("boxed – Short wrapper", Short.valueOf((short) -1234), (short) -1234), Arguments.of("boxed – Long larger than Short.MAX_VALUE (wrap)", Long.valueOf(40000L), (short) -25536), Arguments.of("boxed – BigDecimal with fraction (truncation)", new BigDecimal("12345.67"), (short) 12345), Arguments.of("boxed – BigInteger exceeding short range (wrap)", new BigInteger("50000"), (short) -15536), // -----------------------------------------------------------------
        // String representations
        Arguments.of("string – \"0\"", "0", (short) 0), Arguments.of("string – \"-123\"", "-123", (short) -123), Arguments.of("string – \"32767\" (max)", "32767", (short) 32767), Arguments.of("string – \"32768\" (wrap)", "32768", (short) -32768), Arguments.of("string – non‑numeric \"abc\"", "abc", NumberFormatException.class), Arguments.of("string – decimal string \"123.45\" (truncation)", "123.45", (short) 123), // -----------------------------------------------------------------
        // Boolean values
        Arguments.of("boolean – true → 1", true, (short) 1), Arguments.of("boolean – false → 0", false, (short) 0), // -----------------------------------------------------------------
        // Character conversion
        Arguments.of("character – 'A' (Unicode 65)", 'A', (short) 65), Arguments.of("character – '\\uFFFF' (wrap to -1)", '\uFFFF', (short) -1), // -----------------------------------------------------------------
        // Unsupported types – should throw IllegalArgumentException
        Arguments.of("unsupported – java.util.Date", new Date(), IllegalArgumentException.class), Arguments.of("unsupported – generic Object", new Object(), IllegalArgumentException.class), Arguments.of("unsupported – LocalDate", LocalDate.now(), IllegalArgumentException.class), Arguments.of("unsupported – LocalDateTime", LocalDateTime.now(), IllegalArgumentException.class), Arguments.of("unsupported – ZonedDateTime", ZonedDateTime.now(), IllegalArgumentException.class), Arguments.of("unsupported – java.sql.Timestamp", new Timestamp(System.currentTimeMillis()), IllegalArgumentException.class), Arguments.of("unsupported – empty string", "", NumberFormatException.class), Arguments.of("unsupported – malformed numeric string \"12a34\"", "12a34", NumberFormatException.class), Arguments.of("unsupported – collection ArrayList", new ArrayList<>(), IllegalArgumentException.class), // -----------------------------------------------------------------
        // NaN / Infinity values – should throw IllegalArgumentException
        Arguments.of("NaN – Double.NaN", Double.NaN, IllegalArgumentException.class), Arguments.of("Infinity – Double.POSITIVE_INFINITY", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("NaN – Float.NaN", Float.NaN, IllegalArgumentException.class), Arguments.of("Infinity – Float.NEGATIVE_INFINITY", Float.NEGATIVE_INFINITY, IllegalArgumentException.class));
    }

    /**
     * {@link Converter#convert2short(Object)} must return 0 when the argument is {@code null}.
     */
    @Test
    void convert2short_NullInput_ReturnsZero() {
        short result = Converter.convert2short(null);
        assertEquals((short) 0, result, "Null input should yield primitive logical zero");
    }

    /**
     * Verifies that {@code convert2short} delegates to the singleton {@code Converter.instance}
     * and returns whatever the mocked {@code convert} method supplies.
     */
    @Test
    void convert2short_DelegatesToInstanceConvert() {
        // Arrange – create a mock of the internal Converter implementation and replace the static instance.
        com.cedarsoftware.util.convert.Converter mockConverter = mock(com.cedarsoftware.util.convert.Converter.class);
        Converter.instance = mockConverter;
        Object source = "42";
        when(mockConverter.convert(source, short.class)).thenReturn((short) 42);
        // Act
        short actual = Converter.convert2short(source);
        // Assert – the mock was invoked correctly and the returned value matches the stub.
        assertEquals((short) 42, actual, "Returned value should be whatever the mock provides");
        verify(mockConverter, times(1)).convert(source, short.class);
    }

    /**
     * When a non‑null, non‑mocked value is supplied the real conversion logic should be used.
     * This test uses an {@link Integer} source which the library knows how to convert to {@code short}.
     */
    @Test
    void convert2short_ValidInteger_ReturnsConvertedShort() {
        // within the range of a short
        Integer source = 123;
        short result = Converter.convert2short(source);
        assertEquals((short) 123, result, "Integer 123 should be converted to short 123");
    }

    /**
     * Parameterized test that exercises the full matrix of conversion scenarios described
     * in the supplied JSON test cases.  Each argument consists of:
     * <ul>
     *   <li>a human‑readable description (used as the test name),</li>
     *   <li>the input object to be converted,</li>
     *   <li>the expected result – either a {@code Short} value or an exception class.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideConvert2shortCases")
    void convert2short_VariousScenarios(String description, Object input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception.
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> Converter.convert2short(input), () -> description + " – expected exception " + exClass.getSimpleName());
        } else {
            // Expected a numeric short value.
            short actual = Converter.convert2short(input);
            short expectedShort = ((Number) expected).shortValue();
            assertEquals(expectedShort, actual, () -> description + " – expected short " + expectedShort + " but got " + actual);
        }
    }
}