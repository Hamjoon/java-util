package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URI;

/**
 * Tests for {@link StringConversions#toURI(Object, Converter)}.
 */
public class StringConversions_toURI_16_SBTest {

    @Test
    public void testToURI() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null", StringConversions.toURI(null, mockConverter));

        // 2. Empty string input should return null
        assertNull("Empty string must produce null", StringConversions.toURI("", mockConverter));

        // 3. Valid URI string should be converted correctly
        String validUriString = "http://example.com/path?query=1#frag";
        URI expectedUri = URI.create(validUriString);
        URI actualUri = StringConversions.toURI(validUriString, mockConverter);
        assertEquals("Valid URI string should be converted to matching URI", expectedUri, actualUri);

        // 4. Invalid URI string should cause IllegalArgumentException
        String invalidUriString = "http://[invalid]";
        try {
            StringConversions.toURI(invalidUriString, mockConverter);
            fail("Expected IllegalArgumentException for malformed URI string");
        } catch (IllegalArgumentException e) {
            // Expected exception – test passes
        }

        // 5. Verify that the converter argument is not used (no interactions)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
