package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UrlConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a URL instance and a dummy Converter (not used by the method)
        URL url = new URL("https://example.com/path?query=123");
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = UrlConversions.toMap(url, dummyConverter);

        // Assert: result is a CompactLinkedMap containing exactly one entry
        assertThat(result, instanceOf(CompactLinkedMap.class));
        assertThat(result, aMapWithSize(1));

        // The key used by UrlConversions is the literal string "url"
        String expectedKey = "url";

        // Verify the map contains the expected entry
        assertThat(result, hasEntry(expectedKey, (Object) url.toString()));
        // Additionally, verify that the map returns the same value when queried directly
        assertEquals(url.toString(), result.get(expectedKey));
    }
}
