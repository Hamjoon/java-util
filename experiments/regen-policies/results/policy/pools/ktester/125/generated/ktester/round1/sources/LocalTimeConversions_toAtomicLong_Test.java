import com.cedarsoftware.util.convert.Converter;
// import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toAtomicLong_Test {

    /**
     * Shared {@link Converter} instance used by all test cases.
     */
    private static Converter converter;

    /**
     * A shared, fully‑initialised {@link Converter} used for the “default” test cases.
     */
    private static Converter defaultConverter;

    // Mockito will inject a mock instance
    @Mock
    Converter customConverter;

    /**
     * Dummy class used to test unsupported return types from the mock converter.
     */
    class Dummy {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter with default options – this is sufficient for the built‑in conversions.
//         converter = new Converter();
        // The real Converter implementation can handle the built‑in types without any special options.
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        // expected will be calculated inside the test for Calendar
        return Stream.of(Arguments.of("Direct Long value should be wrapped unchanged.", 123L, new AtomicLong(123L)), Arguments.of("Integer is converted to long and wrapped.", Integer.valueOf(456), new AtomicLong(456L)), Arguments.of("String containing a numeric literal is parsed to long.", "789", new AtomicLong(789L)), Arguments.of("BigInteger is converted to its long value.", new BigInteger("1234567890123"), new AtomicLong(1234567890123L)), Arguments.of("BigDecimal is truncated to long (floor) before wrapping.", new BigDecimal("9876543210.99"), new AtomicLong(9876543210L)), Arguments.of("LocalTime is converted to nanoseconds‑since‑midnight.", LocalTime.of(12, 34, 56, 123000000), new AtomicLong(45296123000000L)), Arguments.of("Calendar instance is converted to its time in milliseconds since epoch.", Calendar.getInstance(), null), Arguments.of("Null input is treated as 0 (the default conversion for null).", null, new AtomicLong(0L)));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("Non‑numeric String should cause NumberFormatException during toLong conversion.", "notANumber", NumberFormatException.class), Arguments.of("String with surrounding whitespace is not trimmed and should cause NumberFormatException.", "   42   ", NumberFormatException.class), Arguments.of("Empty string cannot be parsed to a number and must raise NumberFormatException.", "", NumberFormatException.class), Arguments.of("Decimal string (non‑integral) should cause NumberFormatException during long conversion.", "123.45", NumberFormatException.class));
    }

//     @Test
//     void toAtomicLong_fromLong() {
//         Long source = 123L;
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInteger() {
//         Integer source = 456;
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(456L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromString() {
//         String source = "789";
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(789L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromLocalTime() {
//         // LocalTime is converted to the number of nanoseconds since midnight.
//         // 1:02:03.004
//         LocalTime time = LocalTime.of(1, 2, 3, 4_000_000);
//         // Expected nanos = 1h*3_600_000_000_000 + 2m*60_000_000_000 + 3s*1_000_000_000 + 4_000_000
//         long expectedNanos = (((1L * 3_600_000_000_000L) + (2L * 60_000_000_000L)) + (3L * 1_000_000_000L)) + 4_000_000L;
//         AtomicLong result = LocalTimeConversions.toAtomicLong(time, converter);
//         assertNotNull(result);
//         assertEquals(expectedNanos, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull() {
//         // According to Converter contract, null converts to 0 for numeric primitives.
//         AtomicLong result = LocalTimeConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionsProvider")
//     void toAtomicLong_validConversions(String description, Object source, AtomicLong expected) {
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, defaultConverter);
//         assertNotNull(result, "Result must never be null");
//         if (expected == null) {
//             // Only case where expected is null is the Calendar conversion – compute expected value.
//             if (source instanceof Calendar) {
//                 long expectedValue = ((Calendar) source).getTimeInMillis();
//                 assertEquals(expectedValue, result.get(), () -> "Unexpected AtomicLong value for source: " + source);
//             } else {
//                 fail("Expected value is null but source is not a Calendar");
//             }
//         } else {
//             assertEquals(expected.get(), result.get(), () -> "Unexpected AtomicLong value for source: " + source);
//         }
//     }

//     @Test
//     void toAtomicLong_calendarConversion() {
//         Calendar cal = Calendar.getInstance();
//         // a deterministic timestamp
//         cal.setTimeInMillis(1_600_000_000_000L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(cal, defaultConverter);
//         assertNotNull(result);
//         assertEquals(cal.getTimeInMillis(), result.get(), "Calendar should be converted to its epoch‑millis value.");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidStringProvider")
//     void toAtomicLong_invalidStringShouldThrow(String description, String source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalTimeConversions.toAtomicLong(source, LocalTimeConversions_toAtomicLong_Test.defaultConverter), description);
//     }

//     @Test
//     void toAtomicLong_unsupportedObjectShouldThrow() {
//         Object unsupported = new Object();
//         assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicLong(unsupported, LocalTimeConversions_toAtomicLong_Test.defaultConverter), "Unsupported type should result in ClassCastException.");
//     }

//     @Test
//     void toAtomicLong_longMaxValue() {
//         AtomicLong result = LocalTimeConversions.toAtomicLong(Long.MAX_VALUE, defaultConverter);
//         assertEquals(Long.MAX_VALUE, result.get());
//     }

//     @Test
//     void toAtomicLong_longMinValue() {
//         AtomicLong result = LocalTimeConversions.toAtomicLong(Long.MIN_VALUE, defaultConverter);
//         assertEquals(Long.MIN_VALUE, result.get());
//     }

//     @Test
//     void toAtomicLong_stringOverflowShouldThrow() {
//         // Long.MAX_VALUE + 1
//         String tooBig = "9223372036854775808";
//         assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicLong(tooBig, LocalTimeConversions_toAtomicLong_Test.defaultConverter));
//     }

//     @Test
//     void toAtomicLong_bigIntegerOverflowShouldThrow() {
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> LocalTimeConversions.toAtomicLong(tooBig, LocalTimeConversions_toAtomicLong_Test.defaultConverter));
//     }

//     @Test
//     void toAtomicLong_bigDecimalOverflowShouldThrow() {
//         BigDecimal tooBig = new BigDecimal("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> LocalTimeConversions.toAtomicLong(tooBig, LocalTimeConversions_toAtomicLong_Test.defaultConverter));
//     }

//     @Test
//     void toAtomicLong_customConverterReturnsLong() {
//         // Converter returns a Long (999) irrespective of the source object.
//         when(customConverter.convert(any(), eq(Long.class))).thenReturn(999L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(new Object(), customConverter);
//         assertEquals(999L, result.get());
//     }

//     @Test
//     void toAtomicLong_customConverterReturnsString() {
//         // Converter returns a numeric String; the method should parse it.
//         when(customConverter.convert(any(), eq(Long.class))).thenReturn((Long) (Object) "321");
//         AtomicLong result = LocalTimeConversions.toAtomicLong(new Object(), customConverter);
//         assertEquals(321L, result.get());
//     }

//     @Test
//     void toAtomicLong_customConverterReturnsNull() {
//         // Converter returns null → conversion pipeline treats it as 0.
//         when(customConverter.convert(any(), eq(Long.class))).thenReturn(null);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(new Object(), customConverter);
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_converterThrowsUncheckedException() {
//         // Simulate a converter that throws an IllegalStateException.
//         when(customConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> LocalTimeConversions.toAtomicLong("123", customConverter));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void toAtomicLong_converterReturnsBoolean() {
//         when(customConverter.convert(any(), eq(Long.class))).thenReturn((Long) (Object) Boolean.TRUE);
//         assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicLong(new Object(), customConverter));
//     }

//     @Test
//     void toAtomicLong_converterReturnsCustomObject() {
//         when(customConverter.convert(any(), eq(Long.class))).thenReturn((Long) (Object) new Dummy());
//         assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicLong(new Object(), customConverter));
//     }
}