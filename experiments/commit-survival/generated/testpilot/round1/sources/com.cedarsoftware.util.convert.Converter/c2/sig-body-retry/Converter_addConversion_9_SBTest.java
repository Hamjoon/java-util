package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_SBTest {

    @Test
    public void testAddConversion() throws Exception {
        // Arrange – create a Converter with default options (the no‑arg constructor no longer exists)
        ConverterOptions options = new ConverterOptions();          // <-- added
        Converter converter = new Converter(options);               // <-- use the constructor that accepts options

        // Create two mock Convert implementations
        @SuppressWarnings("unchecked")
        Convert<Object> firstConversion = (Convert<Object>) Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Object> secondConversion = (Convert<Object>) Mockito.mock(Convert.class);

        // Act – first insertion using primitive types (int -> int)
        Convert<?> previous1 = converter.addConversion(int.class, int.class, firstConversion);

        // Assert – no previous conversion should be returned
        assertNull("First insertion should return null because the map was empty", previous1);

        // Act – second insertion using wrapper types (Integer -> Integer)
        // Because Converter normalises primitive types to their wrapper equivalents,
        // this should replace the previous entry and return the first conversion.
        Convert<?> previous2 = converter.addConversion(Integer.class, Integer.class, secondConversion);

        // Assert – the previous conversion should be the one we added first
        assertSame("Second insertion should return the previously stored conversion",
                firstConversion, previous2);

        // Verify internal map state via reflection
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> userDb = (Map<?, ?>) userDbField.get(null); // static field

        // The map should contain exactly one entry (the latest conversion)
        assertEquals("USER_DB should contain exactly one conversion after replacement", 1, userDb.size());

        // Build the expected key using the same normalisation logic as Converter
        Class<?> keySource = ClassUtilities.toPrimitiveWrapperClass(Integer.class);
        Class<?> keyTarget = ClassUtilities.toPrimitiveWrapperClass(Integer.class);

        // Access the private static pair method to construct the expected key
        java.lang.reflect.Method pairMethod = Converter.class.getDeclaredMethod("pair", Class.class, Class.class);
        pairMethod.setAccessible(true);
        Object actualKey = pairMethod.invoke(null, keySource, keyTarget);

        // Retrieve the stored conversion for the key
        Object storedConversion = userDb.get(actualKey);
        assertSame("The stored conversion should be the second (most recent) conversion",
                secondConversion, storedConversion);
    }
}
