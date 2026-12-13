package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.net.URI;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toURI_16_SBTest {

    @Test
    public void testToURI() {
        // null input should return null
        assertNull(StringConversions.toURI(null, null));

        // empty string should return null
        assertNull(StringConversions.toURI("", null));

        // a valid URI string should be converted correctly
        String uriString = "http://example.com/path?query=1";
        URI expected = URI.create(uriString);
        URI actual = StringConversions.toURI(uriString, null);
        assertEquals(expected, actual);

        // the Converter argument is ignored – passing a mock should not affect the result
        Converter mockConverter = Mockito.mock(Converter.class);
        URI actualWithMock = StringConversions.toURI(uriString, mockConverter);
        assertEquals(expected, actualWithMock);
    }
}
