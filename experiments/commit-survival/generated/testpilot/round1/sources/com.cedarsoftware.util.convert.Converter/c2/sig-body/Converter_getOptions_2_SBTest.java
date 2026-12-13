package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getOptions_2_SBTest {

    @Test
    public void testGetOptions() {
        // Create a Converter instance using the default constructor.
        Converter converter = new Converter();

        // Retrieve the options object for the first time.
        ConverterOptions first = converter.getOptions();
        assertNotNull("The first call to getOptions() should not return null.", first);

        // Retrieve the options object a second time.
        ConverterOptions second = converter.getOptions();
        assertNotNull("The second call to getOptions() should not return null.", second);

        // The two retrieved objects must be the same instance (the internal field is returned).
        assertSame("Multiple calls to getOptions() must return the same instance.", first, second);

        // Mutate a known option and verify the change is visible through the second reference.
        // Here we use the 'allowNull' flag which is present in ConverterOptions.
        boolean original = first.isAllowNull();
        first.setAllowNull(!original);
        assertEquals("Changing an option via the first reference must affect the second reference.",
                !original, second.isAllowNull());
    }
}
