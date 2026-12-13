package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SBTest {

    /**
     * Tests the array‑to‑array conversion logic of {@link Converter#isConversionSupportedFor(Class, Class)}.
     * The test uses a small {@code TestConverter} subclass that overrides the protected lookup methods
     * to provide deterministic behaviour without relying on the full conversion infrastructure.
     *
     * <ul>
     *   <li>Integer[] → Number[] should be supported because Integer → Number is supported via inheritance.</li>
     *   <li>String[]  → Integer[] should be unsupported because String → Integer has no conversion.</li>
     * </ul>
     */
    @Test
    public void testIsConversionSupportedFor() {
        // Arrange – a Converter that pretends only Integer→Number inheritance conversion exists.
        class TestConverter extends Converter {
            // No cached converters.
            @Override
            protected Convert<?> getCachedConverter(Class<?> source, Class<?> target) {
                return null;
            }

            // No direct DB converters.
            @Override
            protected Convert<?> getConversionFromDBs(Class<?> source, Class<?> target) {
                return null;
            }

            // Collection conversion is supported only for array‑to‑array cases.
            @Override
            protected boolean isCollectionConversionSupported(Class<?> source, Class<?> target) {
                return source.isArray() && target.isArray();
            }

            // Inheritance conversion is supported only for Integer → Number.
            @Override
            protected Convert<?> getInheritedConverter(Class<?> source, Class<?> target) {
                if (source == Integer.class && target == Number.class) {
                    return new Convert<Object>() {
                        @Override public Object convert(Object source) { return source; }
                    };
                }
                return null;
            }
        }

        Converter converter = new TestConverter();

        // Act & Assert – supported conversion (Integer[] → Number[])
        boolean supported = converter.isConversionSupportedFor(Integer[].class, Number[].class);
        assertTrue("Array conversion should be supported when component conversion is supported", supported);

        // Act & Assert – unsupported conversion (String[] → Integer[])
        boolean unsupported = converter.isConversionSupportedFor(String[].class, Integer[].class);
        assertFalse("Array conversion should be unsupported when component conversion is not supported", unsupported);
    }
}
