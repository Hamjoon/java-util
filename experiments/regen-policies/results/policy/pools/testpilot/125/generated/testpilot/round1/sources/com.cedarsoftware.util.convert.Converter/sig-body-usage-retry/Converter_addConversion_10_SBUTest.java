package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link Converter#addConversion(Class, Class, Convert)} method.
 * The test verifies:
 * <ul>
 *   <li>The method returns {@code null} when no previous conversion existed.</li>
 *   <li>The source and target classes are automatically converted to their wrapper types.</li>
 *   <li>The previously‑registered conversion is returned when a new conversion for the same pair is added.</li>
 *   <li>The registered conversion is actually used by {@link Converter#convert(Object, Class)}.</li>
 * </ul>
 */
public class Converter_addConversion_10_SBUTest {

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // -----------------------------------------------------------------
        // 1st conversion: int -> char (primitive types). The method should
        //    store the conversion under Integer.class -> Character.class.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Object> mockFirst = (Convert<Object>) Mockito.mock(Convert.class);
        Mockito.when(mockFirst.convert(Mockito.any(), Mockito.eq(converter)))
               .thenReturn("firstResult");

        // No previous conversion exists, so the return value must be null
        Convert<?> previous = converter.addConversion(int.class, char.class, mockFirst);
        assertNull("First addition should return null because no prior conversion existed", previous);

        // The conversion should be usable via wrapper types as well as primitives
        Object result1 = converter.convert(5, Character.class);
        assertEquals("firstResult", result1);
        Mockito.verify(mockFirst).convert(Mockito.eq(5), Mockito.eq(converter));

        // -----------------------------------------------------------------
        // 2nd conversion: Integer -> Character (same logical pair as above).
        //    The method must return the previously stored conversion (mockFirst).
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<Object> mockSecond = (Convert<Object>) Mockito.mock(Convert.class);
        Mockito.when(mockSecond.convert(Mockito.any(), Mockito.eq(converter)))
               .thenReturn("secondResult");

        Convert<?> returned = converter.addConversion(Integer.class, Character.class, mockSecond);
        assertSame("Adding a conversion for an existing pair should return the previous Convert instance",
                   mockFirst, returned);

        // The new conversion should now be in effect
        Object result2 = converter.convert(10, char.class);
        assertEquals("secondResult", result2);
        Mockito.verify(mockSecond).convert(Mockito.eq(10), Mockito.eq(converter));
    }
}
