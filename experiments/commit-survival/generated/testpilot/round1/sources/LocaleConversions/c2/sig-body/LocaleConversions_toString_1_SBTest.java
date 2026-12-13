package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Locale;

/**
 * Tests for {@link LocaleConversions#toString(Object, Converter)}.
 */
public class LocaleConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known Locale and a mock Converter (which should not be used)
        Locale locale = Locale.US; // en-US
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = LocaleConversions.toString(locale, mockConverter);

        // Assert: the result must be the language tag of the Locale
        assertEquals("en-US", result);

        // Verify that the Converter was never interacted with (method should ignore it)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
