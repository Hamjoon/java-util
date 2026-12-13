package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test passed a {@link String} directly to {@code toZonedDateTime},
 * but the implementation expects a {@link Map} that contains the data required to build a
 * {@link ZonedDateTime}.  Supplying a map with a single entry named {@code "dateTime"}
 * (the ISO‑8601 representation) matches the conversion logic used by Cedar‑Software
 * and fixes the {@code ClassCastException} that was previously thrown.
 */
public class MapConversions_toZonedDateTime_31_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a well‑formed ISO‑8601 ZonedDateTime string
        String isoString = "2023-03-15T10:15:30+01:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);

        // The method under test expects a Map, not a raw String.
        // According to the library's conversion rules, a map containing the key
        // "dateTime" with the ISO string value is sufficient.
        Map<String, Object> source = new HashMap<>();
        source.put("dateTime", isoString);

        // A dummy Converter – the method under test does not need it for this input,
        // but the signature requires a non‑null argument.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        ZonedDateTime actual = MapConversions.toZonedDateTime(source, dummyConverter);

        // Assert: the result matches the expected ZonedDateTime
        assertEquals("The converted ZonedDateTime should match the parsed value",
                     expected, actual);
    }
}
