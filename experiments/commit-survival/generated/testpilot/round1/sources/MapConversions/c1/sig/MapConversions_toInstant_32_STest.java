package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toInstant(Object, Converter)}.
 */
public class MapConversions_toInstant_32_STest {

    @Test
    public void testToInstant() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from java.util.Date – no Converter needed.
        // -----------------------------------------------------------------
        Date date = new Date(1_609_459_200_000L); // 2020-12-31T00:00:00Z
        Instant expectedFromDate = Instant.ofEpochMilli(date.getTime());

        Instant resultFromDate = MapConversions.toInstant(date, null);
        assertEquals("Instant derived from Date should match epoch millis", expectedFromDate, resultFromDate);

        // -----------------------------------------------------------------
        // 2) Conversion from a String using a mocked Converter.
        // -----------------------------------------------------------------
        // Prepare a mock Converter that knows how to turn a specific String into an Instant.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        String sourceString = "any-string-will-do";
        Instant expectedFromString = Instant.parse("2022-02-02T02:02:02Z");

        // The MapConversions implementation calls converter.convert(Object, Class) – we mock that.
        Mockito.when(mockConverter.convert(sourceString, Instant.class)).thenReturn(expectedFromString);

        Instant resultFromString = MapConversions.toInstant(sourceString, mockConverter);
        assertEquals("Instant derived via Converter should be the mocked value", expectedFromString, resultFromString);

        // Verify that the mock was actually invoked.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceString, Instant.class);
    }
}
