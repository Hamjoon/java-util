package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toOffsetTime_Test {

    /**
     * The mock Converter used in all tests.
     */
    private Converter mockConverter;

    /**
     * The mock ConverterOptions returned by the mock Converter.
     */
    private ConverterOptions mockOptions;

    /**
     * ZoneId used for the conversion – UTC keeps the expectations simple.
     */
    private static final ZoneId ZONE_ID = ZoneOffset.UTC;

    /**
     * Simple {@link ConverterOptions} implementation exposing only {@link #getZoneId()}.
     */
    private static final class TestConverterOptions implements ConverterOptions {

        private final ZoneId zoneId;

        TestConverterOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }
    }

    /* ---------------------------------------------------------------------------
 * Minimal interfaces required for compilation.
 * In the real project these would be provided by the library.
 * --------------------------------------------------------------------------- */
    interface Converter {

        ConverterOptions getOptions();
    }

    interface ConverterOptions {

        ZoneId getZoneId();
    }

    /**
     * Simple {@link Converter} implementation that returns a {@link ConverterOptions}
     * whose {@link ConverterOptions#getZoneId()} returns the supplied zone.
     */
    private static final class TestConverter implements Converter {

        private final ConverterOptions options;

        TestConverter(ZoneId zone) {
            // Create a mock ConverterOptions that returns the required zone.
            this.options = mock(ConverterOptions.class);
            when(this.options.getZoneId()).thenReturn(zone);
        }

        @Override
        public ConverterOptions getOptions() {
            return options;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh mocks for each test to avoid cross‑test interference.
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZONE_ID);
    }

//     private static Stream<ArgumentsHolder> numericProvider() {
//         return Stream.of(// Integer – zero, positive, negative
//         Arguments.of(Integer.valueOf(0), ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.of("UTC"))), Arguments.of(Integer.valueOf(123456789), ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.ofEpochMilli(123456789L), ZoneId.of("UTC"))), Arguments.of(Integer.valueOf(-123456789), ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.ofEpochMilli(-123456789L), ZoneId.of("UTC"))), // Long – specific instant, max, min
//         Arguments.of(Long.valueOf(1622548800000L), ZoneId.of("America/New_York"), OffsetTime.ofInstant(Instant.ofEpochMilli(1622548800000L), ZoneId.of("America/New_York"))), Arguments.of(Long.MAX_VALUE, ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.ofEpochMilli(Long.MAX_VALUE), ZoneId.of("UTC"))), Arguments.of(Long.MIN_VALUE, ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.ofEpochMilli(Long.MIN_VALUE), ZoneId.of("UTC"))), // AtomicLong – positive and negative
//         Arguments.of(new AtomicLong(1622548800000L), ZoneId.of("Europe/Paris"), OffsetTime.ofInstant(Instant.ofEpochMilli(1622548800000L), ZoneId.of("Europe/Paris"))), Arguments.of(new AtomicLong(-5000L), ZoneId.of("UTC"), OffsetTime.ofInstant(Instant.ofEpochMilli(-5000L), ZoneId.of("UTC"))), // AtomicInteger – value fits into int, but we use its longValue()
//         Arguments.of(new AtomicInteger(1622548800), ZoneId.of("Asia/Tokyo"), OffsetTime.ofInstant(Instant.ofEpochMilli(((AtomicInteger) new AtomicInteger(1622548800)).longValue()), ZoneId.of("Asia/Tokyo"))));
//     }

//     @Test
//     void toOffsetTime_fromLong_returnsCorrectOffsetTime() {
//         // 2021‑05‑05T00:00:00Z
//         long epochMilli = 1_620_000_000_000L;
//         OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZONE_ID);
//         OffsetTime actual = NumberConversions.toOffsetTime(epochMilli, mockConverter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toOffsetTime_fromInteger_returnsCorrectOffsetTime() {
//         // 1970‑01‑19T15:00:00Z (small value for simplicity)
//         int epochMilli = 1_620_000_000;
//         OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZONE_ID);
//         OffsetTime actual = NumberConversions.toOffsetTime(epochMilli, mockConverter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toOffsetTime_fromAtomicLong_returnsCorrectOffsetTime() {
//         AtomicLong atomicLong = new AtomicLong(1_620_000_000_000L);
//         OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(atomicLong.get()), ZONE_ID);
//         OffsetTime actual = NumberConversions.toOffsetTime(atomicLong, mockConverter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toOffsetTime_fromAtomicInteger_returnsCorrectOffsetTime() {
//         AtomicInteger atomicInt = new AtomicInteger(1_620_000_000);
//         OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(atomicInt.get()), ZONE_ID);
//         OffsetTime actual = NumberConversions.toOffsetTime(atomicInt, mockConverter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toOffsetTime_fromBigDecimal_delegatesToBigDecimalConversions() {
//         BigDecimal bd = new BigDecimal("1620000000000");
//         OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(1620000000000L), ZONE_ID);
//         try (MockedStatic<BigDecimalConversions> mocked = mockStatic(BigDecimalConversions.class)) {
//             mocked.when(() -> BigDecimalConversions.toOffsetTime(bd, mockConverter)).thenReturn(expected);
//             OffsetTime actual = NumberConversions.toOffsetTime(bd, mockConverter);
//             mocked.verify(() -> BigDecimalConversions.toOffsetTime(bd, mockConverter), times(1));
//             assertEquals(expected, actual);
//         }
//     }

//     @Test
//     void toOffsetTime_fromBigInteger_delegatesToBigIntegerConversions() {
//         BigInteger bi = new BigInteger("1620000000000");
//         OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochMilli(1620000000000L), ZONE_ID);
//         try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
//             mocked.when(() -> BigIntegerConversions.toOffsetTime(bi, mockConverter)).thenReturn(expected);
//             OffsetTime actual = NumberConversions.toOffsetTime(bi, mockConverter);
//             mocked.verify(() -> BigIntegerConversions.toOffsetTime(bi, mockConverter), times(1));
//             assertEquals(expected, actual);
//         }
//     }

//     @Test
//     void toOffsetTime_unsupportedType_throwsIllegalArgumentException() {
//         String unsupported = "not a number";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toOffsetTime(unsupported, mockConverter));
//         assertTrue(ex.getMessage().contains("Unsupported value"));
//     }

//     @ParameterizedTest(name = "{index}: from={0} zone={1}")
//     @MethodSource("numericProvider")
//     void toOffsetTime_numericTypes(Object from, ZoneId zone, OffsetTime expected) {
//         // Use a real TestConverter so that we can vary the zone per case.
//         Converter converter = new TestConverter(zone);
//         OffsetTime actual = NumberConversions.toOffsetTime(from, converter);
//         assertEquals(expected, actual, () -> "Conversion of " + from.getClass().getSimpleName() + " failed");
//     }

//     @Test
//     void toOffsetTime_nullSource_throwsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toOffsetTime(null, mockConverter));
//         assertTrue(ex.getMessage().contains("Unsupported value"));
//     }

    @Test
    void toOffsetTime_nullConverter_throwsNullPointerException() {
        // The method attempts to call converter.getOptions(); a null reference should cause NPE.
        assertThrows(NullPointerException.class, () -> NumberConversions.toOffsetTime(Integer.valueOf(0), null));
    }

//     @Test
//     void toOffsetTime_converterWithNullOptions_throwsNullPointerException() {
//         Converter converter = mock(Converter.class);
//         // options are null
//         when(converter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> NumberConversions.toOffsetTime(Long.valueOf(0L), converter));
//     }

//     @Test
//     void toOffsetTime_longMaxValue_throwsDateTimeException() {
//         // Long.MAX_VALUE milliseconds is far beyond Instant's supported range.
//         assertThrows(DateTimeException.class, () -> NumberConversions.toOffsetTime(Long.MAX_VALUE, mockConverter));
//     }

//     @Test
//     void toOffsetTime_longMinValue_throwsDateTimeException() {
//         // Long.MIN_VALUE milliseconds is far below Instant's supported range.
//         assertThrows(DateTimeException.class, () -> NumberConversions.toOffsetTime(Long.MIN_VALUE, mockConverter));
//     }
}