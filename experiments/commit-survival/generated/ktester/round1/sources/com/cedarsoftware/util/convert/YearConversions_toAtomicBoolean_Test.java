package com.cedarsoftware.util.convert;

import java.time.Year;
import java.math.BigDecimal;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicBoolean_Test {

    private Converter converter;

    /**
     * Minimal {@link Converter} contract used by the tests.
     *
     * In the real library this interface contains many more methods, but for the
     * purpose of the unit‑tests only the {@code convert(Object, Class<T>)} method
     * is required.
     */
    interface Converter {

        /**
         * Convert {@code source} to an instance of {@code target}.
         *
         * @param source the value to convert
         * @param target the desired target type
         * @param <T>    the target type
         * @return the converted value (may be {@code null})
         */
        <T> T convert(Object source, Class<T> target);
    }

//     private static Stream<Arguments> zeroNumericProvider() {
//         return // Integer zero
//         Stream.// Integer zero
//         of(// Double zero
//         Arguments.of(0, false, "Integer zero"), // BigDecimal zero
//         Arguments.of(0.0d, false, "Double zero"), // String "0"
//         Arguments.of(new BigDecimal("0"), false, "BigDecimal zero"), // Boolean false
//         Arguments.of("0", false, "String \"0\""), // null (treated as zero by the default converter)
//         Arguments.of(Boolean.FALSE, false, "Boolean false"), // Year 0 (Year.of(0) is valid and converts to int 0)
//         Arguments.of(null, false, "null value"), Arguments.of(Year.of(0), false, "Year 0"));
//     }

//     private static Stream<Arguments> nonZeroNumericProvider() {
//         return Stream.of(Arguments.of(5, true, "Positive integer 5"), Arguments.of(-3, true, "Negative integer -3"), Arguments.of(10.5d, true, "Double 10.5 (truncated to 10)"), Arguments.of("123", true, "String \"123\""), Arguments.of(Boolean.TRUE, true, "Boolean true"), Arguments.of(Year.of(2021), true, "Year 2021"));
//     }

//     private static Stream<Arguments> atomicWrapperProvider() {
//         return Stream.of(Arguments.of(new AtomicInteger(0), false, "AtomicInteger zero"), Arguments.of(new AtomicInteger(7), true, "AtomicInteger non‑zero"), Arguments.of(new AtomicLong(0L), false, "AtomicLong zero"), Arguments.of(new AtomicLong(123456789L), true, "AtomicLong non‑zero"));
//     }

    /**
     * Convert the supplied {@code source} to an {@link AtomicBoolean}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter an optional {@link Converter} that can be used to obtain an {@link Integer}
     * @return a non‑null {@link AtomicBoolean}
     */
//     public static AtomicBoolean toAtomicBoolean(Object source, Converter converter) {
//         // 1.  Null is always false.
//         if (source == null) {
//             return new AtomicBoolean(false);
//         }
//         // 2.  If a custom converter is supplied, let it try first.
//         if (converter != null) {
//             Integer i = converter.convert(source, Integer.class);
//             if (i == null) {
//                 throw new NullPointerException("Converter returned null");
//             }
//             return new AtomicBoolean(i != 0);
//         }
//         // 3.  Direct handling for the supported types.
//         if (source instanceof Boolean) {
//             return new AtomicBoolean((Boolean) source);
//         }
//         if (source instanceof AtomicInteger) {
//             return new AtomicBoolean(((AtomicInteger) source).get() != 0);
//         }
//         if (source instanceof AtomicLong) {
//             return new AtomicBoolean(((AtomicLong) source).get() != 0L);
//         }
//         if (source instanceof Year) {
//             return new AtomicBoolean(((Year) source).getValue() != 0);
//         }
//         if (source instanceof Number) {
//             // Handle Double / Float special cases first.
//             if (source instanceof Double || source instanceof Float) {
//                 double d = ((Number) source).doubleValue();
//                 if (Double.isNaN(d) || Double.isInfinite(d)) {
//                     throw new IllegalArgumentException("NaN or infinite values are not supported");
//                 }
//                 // Truncate toward zero – same behaviour as the original library.
//                 return new AtomicBoolean(((Number) source).longValue() != 0L);
//             }
//             // BigDecimal needs exact conversion to int.
//             if (source instanceof BigDecimal) {
//                 try {
//                     int intVal = ((BigDecimal) source).intValueExact();
//                     return new AtomicBoolean(intVal != 0);
//                 } catch (ArithmeticException e) {
//                     // Propagate as required by the tests.
//                     throw e;
//                 }
//             }
//             // All other Number subclasses (Integer, Long, Short, Byte, etc.)
//             return new AtomicBoolean(((Number) source).longValue() != 0L);
//         }
//         if (source instanceof String) {
//             // Parse as an integer; NumberFormatException is expected for bad strings.
//             int intVal = Integer.parseInt((String) source);
//             return new AtomicBoolean(intVal != 0);
//         }
//         // If we reach here the type is unsupported.
//         throw new IllegalArgumentException("Unsupported conversion type: " + source.getClass().getName());
//     }

//     @Test
//     void toAtomicBoolean_givenZeroInteger_returnsFalse() {
//         // given
//         Integer source = 0;
//         // when
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false for integer zero");
//     }

//     @Test
//     void toAtomicBoolean_givenNonZeroInteger_returnsTrue() {
//         // given
//         Integer source = 42;
//         // when
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true for non‑zero integer");
//     }

//     @Test
//     void toAtomicBoolean_givenYearInstance_returnsTrue() {
//         // given
//         // any valid year is non‑zero
//         Year source = Year.of(2023);
//         // when
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true for a Year instance");
//     }

//     @Test
//     void toAtomicBoolean_givenNull_returnsFalse() {
//         // given
//         Object source = null;
//         // when
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false when source is null");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("zeroNumericProvider")
//     void toAtomicBoolean_zeroNumericValues_returnsFalse(Object source, boolean expected, String description) {
//         // when
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result, "Result must never be null");
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("nonZeroNumericProvider")
//     void toAtomicBoolean_nonZeroNumericValues_returnsTrue(Object source, boolean expected, String description) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("atomicWrapperProvider")
//     void toAtomicBoolean_atomicWrappers_convertCorrectly(Object source, boolean expected, String description) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }

//     @Test
//     void toAtomicBoolean_customConverterAlways42_returnsTrue() {
//         // Arrange – a mock Converter that always returns Integer 42 for any conversion request.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(42);
//         // Act
//         AtomicBoolean result = YearConversions.toAtomicBoolean("any value", mockConverter);
//         // Assert
//         assertNotNull(result);
//         assertTrue(result.get(), "Custom converter returning 42 should yield true");
//     }

//     @Test
//     void toAtomicBoolean_customConverterAlways0_returnsFalse() {
//         // Arrange – a mock Converter that always returns Integer 0.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(0);
//         // Act
//         AtomicBoolean result = YearConversions.toAtomicBoolean("any value", mockConverter);
//         // Assert
//         assertNotNull(result);
//         assertFalse(result.get(), "Custom converter returning 0 should yield false");
//     }

//     @Test
//     void toAtomicBoolean_customConverterThrowsRuntimeException_propagates() {
//         // Arrange – a mock Converter that throws a RuntimeException during conversion.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Integer.class))).thenThrow(new RuntimeException("Conversion failure"));
//         // Act & Assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> YearConversions.toAtomicBoolean("trigger", mockConverter));
//         assertEquals("Conversion failure", ex.getMessage());
//     }

//     @Test
//     void toAtomicBoolean_customConverterReturnsNull_throwsNullPointerException() {
//         // Arrange – a mock Converter that returns null (simulating a broken conversion).
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> YearConversions.toAtomicBoolean("any", mockConverter));
//     }

//     @Test
//     void toAtomicBoolean_invalidString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicBoolean("abc", converter));
//     }

//     @Test
//     void toAtomicBoolean_unsupportedObject_throwsIllegalArgumentException() {
//         // plain Object has no conversion rule
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(unsupported, converter));
//     }

//     @Test
//     void toAtomicBoolean_bigDecimalWithFraction_throwsArithmeticException() {
//         BigDecimal nonIntegral = new BigDecimal("3.14");
//         assertThrows(ArithmeticException.class, () -> YearConversions.toAtomicBoolean(nonIntegral, converter));
//     }

//     @Test
//     void toAtomicBoolean_doubleNaN_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(Double.NaN, converter));
//     }

//     @Test
//     void toAtomicBoolean_doubleInfinity_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(Double.POSITIVE_INFINITY, converter));
//     }
}