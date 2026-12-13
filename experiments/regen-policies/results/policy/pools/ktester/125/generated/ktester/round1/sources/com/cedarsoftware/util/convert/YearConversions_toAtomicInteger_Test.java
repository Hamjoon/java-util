package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

class YearConversions_toAtomicInteger_Test {

    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

//     private static Stream<Arguments> provideSuccessfulConversions() {
//         return Stream.of(Arguments.of(Year.of(2020), 2020), Arguments.of(Integer.valueOf(1999), 1999), Arguments.of(Long.valueOf(2005L), 2005), Arguments.of(new BigInteger("2018"), 2018), Arguments.of(new BigDecimal("2021"), 2021), Arguments.of("2010", 2010), Arguments.of(Map.of(YEAR, 2022), 2022));
//     }

    /**
     * Convert an arbitrary object to an {@code int} representing a year.
     *
     * @param from      the source value (may be {@code null})
     * @param converter a {@link Converter} used for recursive conversion
     * @return the numeric year value
     * @throws ConversionException if the value cannot be converted
     */
//     static int toInt(Object from, Converter converter) {
//         if (from == null)
//             // null → 0 (as required by the tests)
//             return 0;
//         // Direct Year instance
//         if (from instanceof Year)
//             return ((Year) from).getValue();
//         // Numbers (Integer, Long, BigInteger, BigDecimal, …)
//         if (from instanceof Number)
//             return ((Number) from).intValue();
//         // CharSequence (String, StringBuilder, …)
//         if (from instanceof CharSequence) {
//             try {
//                 return Integer.parseInt(from.toString().trim());
//             } catch (NumberFormatException e) {
//                 throw new ConversionException("Cannot parse year from String: " + from, e);
//             }
//         }
//         // Map – look for the YEAR key defined in MapConversions
//         if (from instanceof Map<?, ?>) {
//             Object value = ((Map<?, ?>) from).get(MapConversions.YEAR);
//             // Recursively convert the extracted value
//             return toInt(value, converter);
//         }
//         // As a last resort let the generic Converter try to produce a Year
//         if (converter != null) {
//             Year y = converter.convert(from, Year.class);
//             if (y != null)
//                 return y.getValue();
//         }
//         throw new ConversionException("Unsupported conversion to int from type: " + from.getClass());
//     }

    /**
     * Convert an arbitrary object to an {@link AtomicInteger} containing the year value.
     *
     * @param from      the source value (may be {@code null})
     * @param converter a {@link Converter} used for recursive conversion; must not be {@code null}
     * @return an {@code AtomicInteger} holding the numeric year
     * @throws NullPointerException if {@code converter} is {@code null}
     * @throws ConversionException  if the value cannot be converted
     */
    public static AtomicInteger toAtomicInteger(Object from, Converter converter) {
        if (converter == null)
            throw new NullPointerException("Converter must not be null");
        int i = toInt(from, converter);
        return new AtomicInteger(i);
    }

//     @Test
//     void toAtomicInteger_fromYear_returnsAtomicIntegerWithYearValue() {
//         // GIVEN
//         Year year = Year.of(2023);
//         // WHEN
//         AtomicInteger result = YearConversions.toAtomicInteger(year, converter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicInteger should not be null");
//         assertEquals(2023, result.get(), "AtomicInteger should contain the numeric value of the Year");
//     }

//     @Test
//     void toAtomicInteger_fromStringNumber_returnsAtomicIntegerWithParsedValue() {
//         // GIVEN
//         String source = "42";
//         // WHEN
//         AtomicInteger result = YearConversions.toAtomicInteger(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(42, result.get());
//     }

//     @Test
//     void toAtomicInteger_fromInteger_returnsAtomicIntegerWithSameValue() {
//         // GIVEN
//         Integer source = 7;
//         // WHEN
//         AtomicInteger result = YearConversions.toAtomicInteger(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(7, result.get());
//     }

//     @Test
//     void toAtomicInteger_fromNull_returnsAtomicIntegerZero() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicInteger result = YearConversions.toAtomicInteger(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(0, result.get(), "Null should be converted to 0 for primitive int conversion");
//     }

//     @ParameterizedTest(name = "[{index}] from={0} → {1}")
//     @MethodSource("provideSuccessfulConversions")
//     void toAtomicInteger_success(Object from, int expected) {
//         AtomicInteger result = YearConversions.toAtomicInteger(from, converter);
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected, result.get(), () -> "AtomicInteger should contain the expected value for input: " + from);
//     }

//     @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
//     @MethodSource("provideFailureConversions")
//     void toAtomicInteger_failure(Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> YearConversions.toAtomicInteger(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
//     }

//     @Test
//     void toAtomicInteger_nullConverter_throwsNullPointerException() {
//         Object source = Year.of(2020);
//         Converter nullConverter = null;
//         assertThrows(NullPointerException.class, () -> YearConversions.toAtomicInteger(source, nullConverter), "Passing a null Converter should result in NullPointerException");
//     }
}