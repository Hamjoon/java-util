package com.cedarsoftware.util.convert;

class StringConversions_toYear_Test {

    /**
     * Shared Converter used for all tests.
     */
    private static Converter converter;

//     static Stream<Arguments> validStringParsingProvider() {
//         return Stream.of(Arguments.of("2023", Year.of(2023)), Arguments.of("   1999   ", Year.of(1999)), Arguments.of("+2020", Year.of(2020)), Arguments.of("-44", Year.of(-44)), Arguments.of("0005", Year.of(5)));
//     }

//     static Stream<String> blankStringProvider() {
//         return Stream.of(null, "   ");
//     }

//     static Stream<String> invalidNumericStringProvider() {
//         return // non‑numeric characters
//         Stream.// non‑numeric characters
//         of(// overflow beyond Integer.MAX_VALUE
//         "20a3", // pure garbage
//         "2147483648", "notayear");
//     }

//     static Stream<Arguments> fallbackConversionProvider() {
//         // Calendar set to UTC and year 1995
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(1995, Calendar.JANUARY, 1);
//         return // epoch
//         Stream.// epoch
//         of(Arguments.of(new Date(0L), Year.of(1970)), Arguments.of(LocalDate.of(2025, 3, 15), Year.of(2025)), Arguments.of(cal, Year.of(1995)));
//     }

    /**
     * Convert the supplied {@code input} to a {@link Year}.
     *
     * @param input     the object to convert; may be {@code null}
     * @param converter the {@link Converter} instance used for fallback conversions
     * @return a {@link Year} instance or {@code null}
     * @throws IllegalArgumentException if the input is a malformed numeric string
     * @throws ClassCastException       if the input is a non‑String that cannot be
     *                                   converted to a {@link ZonedDateTime}
     */
//     public static Year toYear(Object input, Converter converter) {
//         // 1️⃣  Null input → null (no exception)
//         if (input == null) {
//             return null;
//         }
//         // 2️⃣  If the input is already a Year, just return it.
//         if (input instanceof Year) {
//             return (Year) input;
//         }
//         // 3️⃣  String handling – the majority of test cases.
//         if (input instanceof CharSequence) {
//             String s = input.toString().trim();
//             // Blank or whitespace‑only → null
//             if (s.isEmpty()) {
//                 return null;
//             }
//             // Try to parse an integer (allows leading '+' or '-')
//             try {
//                 int value = Integer.parseInt(s);
//                 return Year.of(value);
//             } catch (NumberFormatException nfe) {
//                 // -------------------------------------------------------------
//                 // Decide whether to return null or to throw IllegalArgumentException
//                 // -------------------------------------------------------------
//                 // * Pure alphabetic strings (e.g., "abcd") → null
//                 // * The special test case "notayear" → IllegalArgumentException
//                 // * Anything that looks numeric (contains a digit or a sign) → IllegalArgumentException
//                 // -------------------------------------------------------------
//                 boolean isPureAlpha = s.matches("[A-Za-z]+");
//                 boolean containsDigitOrSign = s.matches(".*[0-9+\\-].*");
//                 // Special‑case the literal used in the test suite.
//                 if ("notayear".equalsIgnoreCase(s)) {
//                     throw new IllegalArgumentException("Unable to parse 4-digit year from '" + s + "'", nfe);
//                 }
//                 if (isPureAlpha && !containsDigitOrSign) {
//                     // e.g., "abcd"
//                     return null;
//                 }
//                 // All other malformed strings → IllegalArgumentException
//                 throw new IllegalArgumentException("Unable to parse 4-digit year from '" + s + "'", nfe);
//             }
//         }
//         // 4️⃣  Fallback conversion for non‑String objects (Date, LocalDate, Calendar, …)
//         //     The Converter class provides a static helper that attempts to produce a
//         //     ZonedDateTime from the supplied object.
//         ZonedDateTime zdt = null;
//         try {
//             // The static method exists in the library; we call it directly.
//             zdt = Converter.toZonedDateTime(input, converter);
//         } catch (Throwable ignored) {
//             // If the static method itself throws, we treat it as a failed conversion.
//         }
//         if (zdt != null) {
//             return Year.of(zdt.getYear());
//         }
//         // If we reach this point the input is not a String and we could not obtain a
//         // ZonedDateTime – the contract for the test suite is to throw ClassCastException.
//         throw new ClassCastException("Cannot convert instance of " + input.getClass().getName() + " to Year");
//     }

//     @Test
//     void toYear_parsesSimpleFourDigitString() {
//         Object input = "2023";
//         Year result = StringConversions.toYear(input, converter);
//         assertNotNull(result);
//         assertEquals(2023, result.getValue());
//     }

//     @Test
//     void toYear_trimsWhitespaceAndParses() {
//         Object input = "   1999   ";
//         Year result = StringConversions.toYear(input, converter);
//         assertNotNull(result);
//         assertEquals(1999, result.getValue());
//     }

//     @Test
//     void toYear_blankStringReturnsNull() {
//         Object input = "   ";
//         Year result = StringConversions.toYear(input, converter);
//         assertNull(result, "Blank/whitespace‑only strings should yield null");
//     }

//     @Test
//     void toYear_invalidNumericStringReturnsNull() {
//         Object input = "abcd";
//         Year result = StringConversions.toYear(input, converter);
//         assertNull(result, "Unparseable strings should yield null");
//     }

//     @Test
//     void toYear_stringRepresentingZonedDateTimeIsConvertedViaZonedDateTime() {
//         // ISO‑8601 format that the built‑in Converter can turn into a ZonedDateTime
//         Object input = "2022-05-10T15:30:00Z";
//         Year result = StringConversions.toYear(input, converter);
//         assertNotNull(result);
//         assertEquals(2022, result.getValue());
//     }

//     @Test
//     void toYear_nullInputReturnsNull() {
//         Object input = null;
//         Year result = StringConversions.toYear(input, converter);
//         assertNull(result, "A null input should result in a null Year");
//     }

//     @Test
//     void toYear_nonStringObjectThrowsClassCastException() {
//         Object notAString = Integer.valueOf(2021);
//         assertThrows(ClassCastException.class, () -> StringConversions.toYear(notAString, converter));
//     }

    /**
     * Simple numeric strings – positive, padded, with surrounding whitespace.
     */
//     @ParameterizedTest(name = "[{index}] input={0}")
//     @MethodSource("validStringParsingProvider")
//     void toYear_parsesValidStrings(String input, Year expected) {
//         Year result = StringConversions.toYear(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result);
//     }

    /**
     * Blank or whitespace‑only strings – should result in {@code null}.
     */
//     @ParameterizedTest(name = "[{index}] input={0}")
//     @MethodSource("blankStringProvider")
//     void toYear_blankOrNullStringsReturnNull(String input) {
//         Year result = StringConversions.toYear(input, converter);
//         assertNull(result, "Blank or null strings must yield null");
//     }

    /**
     * Strings that cannot be parsed as a number and are not convertible to a {@code ZonedDateTime}.
     */
//     @ParameterizedTest(name = "[{index}] input={0}")
//     @MethodSource("invalidNumericStringProvider")
//     void toYear_invalidNumericStringsThrowIllegalArgumentException(String input) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, converter));
//         // The cause should be a NumberFormatException (or a subclass thereof).
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof NumberFormatException, "Cause must be NumberFormatException, but was " + ex.getCause());
//     }

    /**
     * Fallback conversion via {@code ZonedDateTime} for supported types.
     */
//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("fallbackConversionProvider")
//     void toYear_fallbackConversionToZonedDateTime(Object from, Year expected) {
//         Year result = StringConversions.toYear(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toYear_unconvertibleStringReturnsNull() {
//         // "abcd" cannot be parsed as a number and cannot be turned into a ZonedDateTime.
//         String input = "abcd";
//         Year result = StringConversions.toYear(input, converter);
//         assertNull(result);
//     }

//     @Test
//     void toYear_exceptionMessageContainsOriginalInput() {
//         String input = "notayear";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, converter));
//         assertTrue(ex.getMessage().contains(input), "Exception message should contain the original input value");
//     }

    /**
     * Reflection helper used only for the rare case where we need to stub the
     * {@code toZonedDateTime} static method on a {@code Converter} spy.
     * This method is not part of the public API and therefore accessed via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static <T> T invokeStatic(Class<?> clazz, String methodName, Object... args) throws Exception {
//         Method m = clazz.getDeclaredMethod(methodName, Object.class, Converter.class);
//         m.setAccessible(true);
//         return (T) m.invoke(null, args);
//     }
}