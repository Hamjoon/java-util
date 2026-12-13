package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#getOptions()}.
 */
public class Converter_getOptions_2_STest {

    @Test
    public void testGetOptions() {
        // Create a fresh Converter instance
        Converter converter = new Converter();

        // Retrieve the options object – it must never be null
        Converter.ConverterOptions options = converter.getOptions();
        assertNotNull("Converter.getOptions() returned null", options);

        // Subsequent calls must return the *same* instance (options are mutable)
        assertSame("Subsequent calls to getOptions() should return the same instance",
                options, converter.getOptions());

        // Verify that a known option field exists and can be mutated.
        // The field name "allowNulls" is part of the public API of ConverterOptions.
        try {
            Field allowNullsField = options.getClass().getDeclaredField("allowNulls");
            allowNullsField.setAccessible(true);

            // Capture the default value (the library defines a default, we just read it)
            boolean defaultValue = (boolean) allowNullsField.get(options);

            // Flip the value
            allowNullsField.set(options, !defaultValue);

            // Retrieve the options again and ensure the change persisted
            boolean mutatedValue = (boolean) allowNullsField.get(converter.getOptions());
            assertEquals("Mutating the option field should be reflected in the Converter",
                    !defaultValue, mutatedValue);
        } catch (NoSuchFieldException e) {
            fail("ConverterOptions does not contain the expected field 'allowNulls': " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to access or modify the 'allowNulls' field: " + e);
        }
    }
}
