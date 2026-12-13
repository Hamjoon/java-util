package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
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
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
// <-- import the concrete Converter implementation
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Converter_convert2String_Test {

    /**
     * Holds the original singleton instance so it can be restored after the tests.
     */
    private static Converter originalInstance;

    /**
     * Mocked instance that will replace {@link Converter#instance} during each test.
     */
    private Converter mockedInstance;

    /**
     * Simple custom object that overrides {@code toString()} for testing.
     */
    private static final class CustomObject {

        private final int value;

        CustomObject(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomObject[value=" + value + "]";
        }
    }

    /**
     * Dummy class used to trigger a conversion that throws an exception.
     */
    private static final class DummyConversionException {
        // No content needed – the class exists solely for the test.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the real singleton so we can restore it later.
        originalInstance = com.cedarsoftware.util.Converter.instance;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for every test and inject it into the static field.
        mockedInstance = mock(Converter.class);
        com.cedarsoftware.util.Converter.instance = mockedInstance;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the mock reference; the static field will be overwritten in the next @BeforeEach.
        mockedInstance = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original singleton to avoid side‑effects for other test classes.
        com.cedarsoftware.util.Converter.instance = originalInstance;
    }

    /* --------------------------------------------------------------------- */
    private void withRealInstance(Runnable testBody) {
        // Create a real Converter implementation with default options.
        com.cedarsoftware.util.convert.Converter real = new com.cedarsoftware.util.convert.Converter(new DefaultConverterOptions());
        com.cedarsoftware.util.Converter.instance = real;
        try {
            testBody.run();
        } finally {
            // Restore the mock so the @AfterEach cleanup works as intended.
            com.cedarsoftware.util.Converter.instance = mockedInstance;
        }
    }

    private static Stream<Arguments> standardConversionsProvider() {
        Date date = new Date(1700000000000L);
        CustomObject custom = new CustomObject(42);
        return Stream.of(Arguments.of("Integer value should be converted to its textual representation.", 123, "123"), Arguments.of("A String is already of the target type; the method should return the same instance.", "sample text", "sample text"), Arguments.of("Boolean true should be converted to the string \"true\".", true, "true"), Arguments.of("A Date instance should be converted using its default toString representation.", date, "2023-11-14T04:53:20.000+0000"), Arguments.of("User‑defined type falls back to toString()", custom, "CustomObject[value=42]"));
    }

    private static Stream<Arguments> numericEdgeCasesProvider() {
        return Stream.of(Arguments.of("Zero integer should be converted to the string \"0\".", 0, "0"), Arguments.of("Negative integer should retain the sign.", -42, "-42"), Arguments.of("Double value should preserve its decimal representation.", 3.1415926535, "3.1415926535"), Arguments.of("Scientific notation double should use Double.toString format.", 12300000000.0, "1.23E10"), Arguments.of("Byte (as Integer literal) conversion.", 127, "127"), Arguments.of("Short (as Integer literal) conversion.", 32767, "32767"));
    }

    private static Stream<Arguments> wrapperAndPrimitiveProvider() {
        return Stream.of(Arguments.of("Boolean true (primitive) should be converted to \"true\".", true, "true"), Arguments.of("Boolean false (primitive) should be converted to \"false\".", false, "false"), Arguments.of("Character represented as a single‑character String should stay unchanged.", "A", "A"), Arguments.of("java.lang.Character instance should be converted to its single‑character string.", new Character('Z'), "Z"));
    }

    private static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of("BigDecimal should preserve scale.", new BigDecimal("12345678901234567890.12345"), "12345678901234567890.12345"), Arguments.of("BigInteger should be converted using its toString representation.", new BigInteger("98765432109876543210"), "98765432109876543210"));
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of("AtomicInteger should be converted to its int value string.", new AtomicInteger(5), "5"), Arguments.of("AtomicLong should be converted to its long value string.", new AtomicLong(1234567890123L), "1234567890123"), Arguments.of("AtomicBoolean should be converted to \"true\".", new AtomicBoolean(true), "true"));
    }

    private static Stream<Arguments> java8DateTimeProvider() {
        return Stream.of(Arguments.of("LocalDate should be converted to ISO‑8601.", LocalDate.parse("2023-11-14"), "2023-11-14"), Arguments.of("LocalDateTime should be converted to ISO‑8601 without offset.", LocalDateTime.parse("2023-11-14T12:34:56"), "2023-11-14T12:34:56"), Arguments.of("ZonedDateTime should include zone information.", ZonedDateTime.parse("2023-11-14T12:34:56+01:00[Europe/Paris]"), "2023-11-14T12:34:56+01:00[Europe/Paris]"));
    }

    private static Stream<Arguments> legacyDateTimeProvider() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1700000000000L);
        Timestamp ts = new Timestamp(1700000000000L);
        return Stream.of(Arguments.of("Calendar instance should be converted to ISO‑like string.", cal, "2023-11-14T04:53:20.000+0000"), Arguments.of("Timestamp should be converted using its default toString format.", ts, "2023-11-14 04:53:20.0"));
    }

    private static Stream<Arguments> stringEdgeCasesProvider() {
        return Stream.of(Arguments.of("Empty string should be returned unchanged.", "", ""), Arguments.of("Whitespace‑only string should be returned unchanged.", "   ", "   "));
    }

    private static Stream<Arguments> otherObjectsProvider() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        return Stream.of(Arguments.of("List's toString() representation should be used.", list, "[1, 2, 3]"), Arguments.of("Map's toString() representation should be used as a fallback.", map, "{a=1, b=2}"));
    }

    @Test
    void convert2String_givenNull_returnsEmptyString() {
        // Act
        String result = com.cedarsoftware.util.Converter.convert2String(null);
        // Assert
        assertEquals("", result, "convert2String(null) should return an empty string");
        // No interaction with the mocked instance is expected for a null argument.
        verifyNoInteractions(mockedInstance);
    }

    @Test
    void convert2String_givenNonNullObject_delegatesToInstanceConvert() {
        // Arrange
        Object source = new Object();
        String expected = "mocked conversion";
        // Configure the mock to return the expected string when called with the source object.
        when(mockedInstance.convert(source, String.class)).thenReturn(expected);
        // Act
        String result = com.cedarsoftware.util.Converter.convert2String(source);
        // Assert
        assertEquals(expected, result, "convert2String should return the value produced by instance.convert");
        // Verify that the mock was called exactly once with the correct parameters.
        verify(mockedInstance, times(1)).convert(source, String.class);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardConversionsProvider")
    void convert2String_standardConversions(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericEdgeCasesProvider")
    void convert2String_numericEdgeCases(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("wrapperAndPrimitiveProvider")
    void convert2String_wrapperAndPrimitive(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumberProvider")
    void convert2String_bigNumbers(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicProvider")
    void convert2String_atomicTypes(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("java8DateTimeProvider")
    void convert2String_java8DateTime(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("legacyDateTimeProvider")
    void convert2String_legacyDateTime(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringEdgeCasesProvider")
    void convert2String_stringEdgeCases(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("otherObjectsProvider")
    void convert2String_otherObjects(String description, Object input, String expected) {
        withRealInstance(() -> {
            String result = com.cedarsoftware.util.Converter.convert2String(input);
            assertEquals(expected, result, description);
        });
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convert2String_customConversionThrowsException() {
        // Arrange: configure the mock to throw IllegalArgumentException for this class
        DummyConversionException dummy = new DummyConversionException();
        when(mockedInstance.convert(eq(dummy), eq(String.class))).thenThrow(new IllegalArgumentException());
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> com.cedarsoftware.util.Converter.convert2String(dummy), "Exception from custom conversion should propagate");
        assertNotNull(thrown);
        // Verify that the mock was invoked exactly once.
        verify(mockedInstance, times(1)).convert(dummy, String.class);
    }
}
