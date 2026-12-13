package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_2_SBTest {

    @Test
    public void testGetOptions() {
        // Create a Converter instance using the required ConverterOptions argument.
        ConverterOptions opts = new ConverterOptions();
        Converter converter = new Converter(opts);

        // Retrieve the options object for the first time.
        ConverterOptions first = converter.getOptions();
        assertNotNull("The first call to getOptions() should not return null.", first);

        // Retrieve the options object a second time.
        ConverterOptions second = converter.getOptions();
        assertNotNull("The second call to getOptions() should not return null.", second);

        // The two retrieved objects must be the same instance (the internal field is returned).
        assertSame("Multiple calls to getOptions() must return the same instance.", first, second);

        // Mutate a known option (allowNull) and verify the change is visible through the second reference.
        // ConverterOptions exposes its fields directly, so we modify the field.
        boolean original = first.allowNull;
        first.allowNull = !original;
        assertEquals("Changing an option via the first reference must affect the second reference.",
                !original, second.allowNull);
    }
}
