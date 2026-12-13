package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.StringConversions;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toDuration(Object, Converter)}.
 */
public class StringConversions_toDuration_19_STest {

    @Test(expected = IllegalArgumentException.class)
    public void testToDuration_NullInputThrowsException() {
        // Null input should throw an IllegalArgumentException (the method tries to parse "null")
        StringConversions.toDuration(null, null);
    }

    @Test
    public void testToDuration_AlreadyDurationReturnedUnchanged() {
        // If the source object is already a Duration, the same instance should be returned
        Duration original = Duration.ofHours(2).plusMinutes(15);
        assertSame("When the source is a Duration it should be returned unchanged",
                original, StringConversions.toDuration(original, null));
    }

    @Test
    public void testToDuration_IsoStringParsedCorrectly() {
        // ISO‑8601 string representation should be parsed correctly
        String isoString = "PT1H30M"; // 1 hour 30 minutes
        Duration expectedFromString = Duration.parse(isoString);
        assertEquals("ISO‑8601 string should be parsed to the correct Duration",
                expectedFromString, StringConversions.toDuration(isoString, null));
    }

    @Test
    public void testToDuration_UsesConverterForUnknownTypes() {
        // When a Converter is supplied, it should be used for non‑String/Duration objects
        Object customObject = new Object();
        Duration expectedFromConverter = Duration.ofSeconds(42);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, Duration.class))
               .thenReturn(expectedFromConverter);

        assertEquals("Converter should be invoked for unknown source types",
                expectedFromConverter, StringConversions.toDuration(customObject, mockConverter));
    }
}
