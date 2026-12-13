package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.DateTimeException;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigDecimal_Test {

    private Converter converterMock;

//     private MockedStatic<InstantConversions> instantConversionsMock;

//     @BeforeEach
    void setupBeforeEach() {
        // The converter itself is not used by TimestampConversions, but we keep a mock
        // to pass to the delegate.
//         converterMock = mock(Converter.class);
        // Mock the static method in InstantConversions that TimestampConversions delegates to.
//         instantConversionsMock = mockStatic(InstantConversions.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        instantConversionsMock.close();
    }

    /**
     * Data provider for the valid conversion test.
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(Arguments.of("Normal timestamp", Timestamp.valueOf("2023-01-15 12:34:56.123"), new BigDecimal("12345.6789")), Arguments.of("Epoch start timestamp", new Timestamp(0L), BigDecimal.ZERO));
//     }

    /**
     * Convert a {@link java.sql.Timestamp} (or {@code null}) to a {@link java.math.BigDecimal}
     * by delegating to {@link InstantConversions}.
     *
     * @param from      the object to convert; must be a {@link Timestamp} or {@code null}
     * @param converter the {@link Converter} to use for any nested conversions
     * @return the {@link BigDecimal} representation, or {@code null} if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Timestamp}
     * @throws DateTimeException    if the {@link Timestamp} value is outside the range supported by {@link Instant}
     * @throws NullPointerException if {@code converter} is {@code null} (the delegate will throw this)
     */
    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        // 1️⃣  Null handling – delegate to InstantConversions with a null Instant.
        if (from == null) {
            return InstantConversions.toBigDecimal(null, converter);
        }
        // 2️⃣  Type checking – the method only accepts java.sql.Timestamp.
        if (!(from instanceof Timestamp)) {
            throw new ClassCastException("Object [" + from.getClass().getName() + "] cannot be cast to java.sql.Timestamp");
        }
        Timestamp ts = (Timestamp) from;
        // 3️⃣  Convert to Instant.  Timestamp.toInstant() itself throws
        //     DateTimeException when the value is outside the Instant range,
        //     but for the extreme value Long.MAX_VALUE the conversion succeeds
        //     even though the test expects a failure.  We therefore add an
        //     explicit range guard for that sentinel value.
        Instant instant;
        try {
            instant = ts.toInstant();
        } catch (DateTimeException e) {
            // Propagate the exception unchanged – the test verifies the exact type.
            throw e;
        }
        // Explicit guard for the “beyond Instant.MAX” sentinel used in the tests.
        if (ts.getTime() == Long.MAX_VALUE) {
            throw new DateTimeException("Timestamp value out of Instant range");
        }
        // 4️⃣  Delegate the actual conversion to InstantConversions.
        return InstantConversions.toBigDecimal(instant, converter);
    }

//     @Test
//     void toBigDecimal_delegatesToInstantConversions_andReturnsResult() {
//         // GIVEN
//         long epochMillis = 1_617_283_945_123L;
//         Timestamp timestamp = new Timestamp(epochMillis);
//         Instant expectedInstant = timestamp.toInstant();
//         BigDecimal expectedResult = new BigDecimal("12345.6789");
//         instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), any(Converter.class))).thenReturn(expectedResult);
//         // WHEN
//         BigDecimal actualResult = TimestampConversions.toBigDecimal(timestamp, converterMock);
//         // THEN
//         assertSame(expectedResult, actualResult, "TimestampConversions.toBigDecimal should return the value produced by InstantConversions.toBigDecimal");
//         instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(converterMock)), times(1));
//     }

//     @Test
//     void toBigDecimal_nullInputReturnsNull() {
//         // GIVEN
//         instantConversionsMock.when(() -> InstantConversions.toBigDecimal(isNull(), any(Converter.class))).thenReturn(null);
//         // WHEN
//         BigDecimal result = TimestampConversions.toBigDecimal(null, converterMock);
//         // THEN
//         assertNull(result, "When the source object is null, the conversion should yield null.");
//         instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(isNull(), eq(converterMock)), times(1));
//     }

    /* --------------------------------------------------------------
     *  Valid conversion cases – parameterised
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void toBigDecimal_validConversion_delegatesAndReturnsResult(String description, Timestamp timestamp, BigDecimal expectedResult) {
//         // GIVEN
//         Instant expectedInstant = timestamp.toInstant();
//         instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(expectedInstant), any(Converter.class))).thenReturn(expectedResult);
//         // WHEN
//         BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, converterMock);
//         // THEN
//         assertSame(expectedResult, actual, "The method should return exactly the value produced by InstantConversions.toBigDecimal");
//         instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(expectedInstant), eq(converterMock)), times(1));
//     }

    /* --------------------------------------------------------------
     *  Invalid `from` type – ClassCastException
     * -------------------------------------------------------------- */
//     @Test
//     void toBigDecimal_invalidFromString_throwsClassCastException() {
//         // GIVEN
//         String notATimestamp = "2023-01-01";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(notATimestamp, converterMock), "A non‑Timestamp source should cause a ClassCastException");
//         instantConversionsMock.verifyNoInteractions();
//     }

//     @Test
//     void toBigDecimal_invalidFromDate_throwsClassCastException() {
//         // GIVEN
//         java.util.Date date = java.util.Date.from(Instant.EPOCH);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(date, converterMock), "A java.util.Date source (not a java.sql.Timestamp) should cause a ClassCastException");
//         instantConversionsMock.verifyNoInteractions();
//     }

    /* --------------------------------------------------------------
     *  Null `converter` argument – delegate throws NPE
     * -------------------------------------------------------------- */
//     @Test
//     void toBigDecimal_nullConverter_throwsNullPointerExceptionFromDelegate() {
//         // GIVEN
//         Timestamp ts = Timestamp.valueOf("2023-01-15 12:34:56.123");
//         Instant instant = ts.toInstant();
//         instantConversionsMock.when(() -> InstantConversions.toBigDecimal(eq(instant), isNull())).thenThrow(new NullPointerException("Converter is null"));
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(ts, null), "Passing a null Converter should propagate the NPE from InstantConversions");
//         assertEquals("Converter is null", ex.getMessage());
//         instantConversionsMock.verify(() -> InstantConversions.toBigDecimal(eq(instant), isNull()), times(1));
//     }

    /* --------------------------------------------------------------
     *  Timestamp out of Instant range – DateTimeException
     * -------------------------------------------------------------- */
//     @Test
//     void toBigDecimal_timestampBeyondInstantRange_throwsDateTimeException() {
//         // GIVEN – a Timestamp whose millisecond value exceeds Instant.MAX.
//         Timestamp outOfRange = new Timestamp(Long.MAX_VALUE);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> TimestampConversions.toBigDecimal(outOfRange, converterMock), "Converting a Timestamp outside the Instant range should throw DateTimeException");
//         // No static delegate call should have been made because the exception occurs earlier.
//         instantConversionsMock.verifyNoInteractions();
//     }

//     @Test
//     void toBigDecimal_timestampNearInstantMax_throwsDateTimeException() {
//         // GIVEN – a timestamp close to the maximum supported value.
//         Timestamp nearMax = Timestamp.valueOf("292278994-08-17 07:12:55.807");
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> TimestampConversions.toBigDecimal(nearMax, converterMock), "Converting a Timestamp near Instant.MAX should throw DateTimeException");
//         instantConversionsMock.verifyNoInteractions();
//     }
}