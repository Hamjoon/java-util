package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Date;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toDouble_Test {

    /**
     * Mocked Converter – the method under test does not use it, but we provide it to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A dummy {@link Converter} implementation used only for type‑checking.
     * The real conversion logic is irrelevant for the {@code toDouble} tests.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
            // The base {@code Converter} requires a {@code ConverterOptions} instance.
            super(new ConverterOptions() {
            });
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object src, Class<T> target) {
            // No‑op implementation – should never be called by toDouble
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will initialise the @Mock fields automatically.
        // Ensure mock has no unexpected interactions.
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the converter was not used by the method under test.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> validConversions() {
        return Stream.of(// Epoch start
        Arguments.of("Epoch start date should convert to 0.0 seconds.", new Date(0L), null, 0.0), // Positive millisecond value
        Arguments.of("Positive millisecond value should be divided by 1000.0.", new Date(1500L), null, 1.5), // Negative millisecond value (pre‑1970)
        Arguments.of("Negative millisecond value (pre‑1970) should be correctly converted.", new Date(-1234L), null, -1.234), // Timestamp subclass
        Arguments.of("Subclass of Date (Timestamp) should be handled identically.", new Timestamp(2000L), null, 2.0), // Large value with a non‑null Converter (ignored)
        Arguments.of("Large millisecond value with a non‑null Converter (which is ignored) should still produce correct result.", new Date(1234567890123L), harmlessConverter(), 1234567890.123));
    }

    private static Stream<Arguments> errorHandling() {
        return Stream.of(// Null source
        Arguments.of("Passing null for the 'from' argument should result in NullPointerException.", null, null, NullPointerException.class), // Wrong type (String)
        Arguments.of("Passing an object that is not a Date (e.g., a String) should cause a ClassCastException.", "2021-01-01", null, ClassCastException.class));
    }

    private static Stream<Arguments> fractionalValues() {
        return Stream.of(Arguments.of("A Date with 1 ms should produce 0.001 seconds.", new Date(1L), null, 0.001), Arguments.of("A negative millisecond value just before the epoch should yield a negative fractional second.", new Date(-1L), null, -0.001), Arguments.of("A typical non‑multiple‑of‑1000 millisecond value to verify correct decimal part.", new Date(12345L), null, 12.345));
    }

    private static Stream<Arguments> subclassConversions() {
        return Stream.of(// java.sql.Date (subclass of java.util.Date)
        Arguments.of("java.sql.Date is a subclass of java.util.Date; conversion must use its getTime() (5000 ms → 5.0 s).", new java.sql.Date(5000L), null, 5.0), // Anonymous Date subclass overriding getTime()
        Arguments.of("Anonymous Date subclass overriding getTime() verifies that the overridden method is used.", new Date(777L) {

            @Override
            public long getTime() {
                return 777L;
            }
        }, null, 0.777));
    }

    private static Stream<Arguments> getTimeExceptionCases() {
        return Stream.of(Arguments.of("Anonymous Date subclass overrides getTime() to throw IllegalStateException; toDouble must propagate the exception.", new Date() {

            @Override
            public long getTime() {
                throw new IllegalStateException("forced getTime failure");
            }
        }, null, IllegalStateException.class), Arguments.of("Subclass of Timestamp overrides getTime() to throw RuntimeException; toDouble should not catch it and let it bubble up.", new Timestamp(0L) {

            @Override
            public long getTime() {
                throw new RuntimeException("runtime from getTime");
            }
        }, null, RuntimeException.class));
    }

    /**
     * Helper method to create a harmless {@link Converter} instance.
     * The {@code DateConversions.toDouble} implementation ignores this argument,
     * so any properly constructed instance is sufficient.
     */
    private static Converter harmlessConverter() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        return new Converter(new ConverterOptions() {
        });
    }

    @Test
    void toDouble_WithStandardDate_ReturnsSeconds() {
        // GIVEN
        // corresponds to 2020-09-13T12:26:40Z
        long millis = 1_600_000_000_000L;
        Date date = new Date(millis);
        double expected = millis / 1000.0;
        // WHEN
        double result = DateConversions.toDouble(date, mockConverter);
        // THEN
        assertEquals(expected, result, 0.000001, "toDouble should convert milliseconds to seconds");
    }

    @Test
    void toDouble_WithTimestamp_ReturnsSeconds() {
        // GIVEN
        long millis = 1_500_000_123_456L;
        Timestamp timestamp = new Timestamp(millis);
        double expected = millis / 1000.0;
        // WHEN
        double result = DateConversions.toDouble(timestamp, mockConverter);
        // THEN
        assertEquals(expected, result, 0.000001, "toDouble should work with java.sql.Timestamp");
    }

    @Test
    void toDouble_WithNullFrom_ThrowsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toDouble(nullObj, mockConverter), "Passing null as the source should throw NullPointerException");
    }

    @Test
    void toDouble_IgnoresConverterParameter() {
        // GIVEN
        // epoch start
        Date date = new Date(0L);
        // WHEN
        double result = DateConversions.toDouble(date, mockConverter);
        // THEN
        assertEquals(0.0, result, 0.000001);
        // Interaction verification is performed in @AfterEach via verifyNoInteractions.
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversions")
    void toDouble_ValidConversions(String description, Object from, Converter converter, double expected) {
        double result = DateConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandling")
    void toDouble_ErrorHandling(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateConversions.toDouble(from, converter), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fractionalValues")
    void toDouble_FractionalValues(String description, Object from, Converter converter, double expected) {
        double result = DateConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDouble_ExtremeValue_LongMax() {
        // GIVEN
        Date date = new Date(Long.MAX_VALUE);
        double expected = Long.MAX_VALUE / 1000.0;
        // WHEN
        double result = DateConversions.toDouble(date, null);
        // THEN
        assertEquals(expected, result, 1e-6, "Maximum long millisecond value should be converted to a double without overflow.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("subclassConversions")
    void toDouble_SubclassConversions(String description, Object from, Converter converter, double expected) {
        double result = DateConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDouble_ConverterIgnored_NonNullThrowingConverter() {
        // GIVEN
        Date date = new Date(12345L);
        // A real Converter instance; the method under test should ignore it.
        Converter harmless = harmlessConverter();
        double expected = 12.345;
        // WHEN
        double result = DateConversions.toDouble(date, harmless);
        // THEN
        assertEquals(expected, result, 1e-12, "Even when a non‑null Converter is supplied, toDouble must ignore it and return the correct double.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getTimeExceptionCases")
    void toDouble_GetTimeExceptionPropagation(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateConversions.toDouble(from, converter), description);
    }
}