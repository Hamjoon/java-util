package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#getOptions()}.
 */
public class Converter_getOptions_2_STest {

    @Test
    public void testGetOptions() {
        // Arrange: create a fresh Converter instance with a fresh options object.
        ConverterOptions initialOptions = new ConverterOptions();
        Converter converter = new Converter(initialOptions);

        // Act: retrieve the options object.
        ConverterOptions firstCall = converter.getOptions();

        // Assert: the options object must never be null.
        assertNotNull("Converter#getOptions() should never return null", firstCall);

        // Act: retrieve the options object a second time.
        ConverterOptions secondCall = converter.getOptions();

        // Assert: both calls must return the exact same instance (cached).
        assertSame("Subsequent calls to getOptions() must return the same instance",
                firstCall, secondCall);

        // Additional sanity check: the options object's string representation should be meaningful.
        // This guards against a completely empty or placeholder implementation.
        assertThat("Options' toString() should produce a non‑empty description",
                firstCall.toString(), Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
