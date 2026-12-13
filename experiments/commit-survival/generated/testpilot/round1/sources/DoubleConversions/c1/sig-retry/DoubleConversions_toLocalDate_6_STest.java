package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} because {@code DoubleConversions.toLocalDate} accesses
 * {@code converter.getOptions()}.  This fixed version supplies a minimal, non‑null
 * {@link Converter} implementation that satisfies the method’s requirements without
 * affecting the conversion logic.
 */
public class DoubleConversions_toLocalDate_6_STest {

    /** A very small stub implementation of {@link Converter} that only supplies
     *  an {@link Options} instance.  All other conversion methods throw
     *  {@link UnsupportedOperationException} because they are never invoked by
     *  {@code DoubleConversions.toLocalDate}.
     */
    private static final class DummyConverter implements Converter {
        @Override
        public Options getOptions() {
            // Return a fresh Options object – the conversion code only needs a non‑null reference.
            return new Options();
        }

        // The remaining methods of the Converter interface are not used by the
        // DoubleConversions.toLocalDate method.  Providing default implementations
        // that throw an exception makes the stub safe and explicit.
        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public <T> T convert(Object source, java.lang.reflect.Type target) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public <T> T convert(Object source, Class<T> target, Options options) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public <T> T convert(Object source, java.lang.reflect.Type target, Options options) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void register(Class<?> sourceClass, Class<?> targetClass, ConverterFunction<?, ?> function) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void register(Class<?> sourceClass, java.lang.reflect.Type targetType, ConverterFunction<?, ?> function) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void unregister(Class<?> sourceClass, Class<?> targetClass) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void unregister(Class<?> sourceClass, java.lang.reflect.Type targetType) {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    private static final Converter DUMMY_CONVERTER = new DummyConverter();

    @Test
    public void testToLocalDate() {
        // 18506 days after 1970‑01‑01 is 2020‑09‑01
        Double epochDays = 18506.0;
        LocalDate expected = LocalDate.of(2020, 9, 1);

        // Direct conversion with a non‑null Converter (the method does not require any
        // special options for Double inputs)
        LocalDate result = DoubleConversions.toLocalDate(epochDays, DUMMY_CONVERTER);
        assertEquals("Conversion of whole‑number Double should yield the correct LocalDate",
                     expected, result);

        // Fractional part should be ignored (truncated) – typical behaviour for epoch‑day conversion
        Double epochDaysWithFraction = 18506.7;
        LocalDate resultWithFraction = DoubleConversions.toLocalDate(epochDaysWithFraction, DUMMY_CONVERTER);
        assertEquals("Fractional part of Double should be truncated when converting to LocalDate",
                     expected, resultWithFraction);
    }
}
