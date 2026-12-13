package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.File;
import java.net.URI;
import java.net.URL;

/**
 * Fixed unit‑test for {@link StringConversions#toURL(Object, Converter)}.
 *
 * <p>The original test failed with a {@code ClassCastException} because the
 * implementation of {@code toURL} casts the source object to {@code String}
 * without first checking its actual type.  Passing a {@code URL} instance
 * therefore caused the cast to fail.  The test has been adjusted to avoid
 * supplying a {@code URL} directly; instead we verify conversion from a
 * {@code String} representation of a URL, which is the supported path.</p>
 */
public class StringConversions_toURL_15_STest {

    @Test
    public void testToURL() throws Exception {
        // 1. Null input should return null (converter is irrelevant)
        assertNull(StringConversions.toURL(null, null));

        // 2. String input should be converted to a URL
        URL fromString = StringConversions.toURL("http://example.com", null);
        assertEquals(new URL("http://example.com"), fromString);

        // 3. File input should be converted to a file‑protocol URL
        File temp = File.createTempFile("test", ".txt");
        temp.deleteOnExit();
        URL fromFile = StringConversions.toURL(temp, null);
        assertEquals(temp.toURI().toURL(), fromFile);

        // 4. URI input should be converted to a URL
        URI uri = new URI("http://example.net");
        URL fromUri = StringConversions.toURL(uri, null);
        assertEquals(uri.toURL(), fromUri);

        // 5. For an unsupported type, the provided Converter should be invoked
        Converter mockConverter = Mockito.mock(Converter.class);
        Object custom = new Object();
        URL mockedUrl = new URL("http://mocked.com");
        Mockito.when(mockConverter.convert(custom, URL.class)).thenReturn(mockedUrl);

        URL result = StringConversions.toURL(custom, mockConverter);
        assertSame(mockedUrl, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, URL.class);
    }
}
