package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toTimeZone(Object, Converter)}.
 */
public class MapConversions_toTimeZone_21_STest {

    @Test
    public void testToTimeZone() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input – the current implementation throws NPE, so we assert that.
        assertThrows(NullPointerException.class,
                () -> MapConversions.toTimeZone(null, mockConverter));

        // 2. Passing an existing TimeZone should return the same instance
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        TimeZone resultNy = MapConversions.toTimeZone(ny, mockConverter);
        assertSame("Passing a TimeZone should return the same instance", ny, resultNy);

        // 3. Passing a valid zone ID string should return the corresponding TimeZone
        String zoneId = "GMT+02:00";
        TimeZone resultFromString = MapConversions.toTimeZone(zoneId, mockConverter);
        assertNotNull("String zone ID should produce a non‑null TimeZone", resultFromString);
        assertEquals("TimeZone ID should match the supplied string", zoneId, resultFromString.getID());

        // 4. Passing a short ID (e.g., \"UTC\") should be resolved correctly
        String shortId = "UTC";
        TimeZone resultShort = MapConversions.toTimeZone(shortId, mockConverter);
        assertNotNull("Short ID should produce a non‑null TimeZone", resultShort);
        assertEquals("TimeZone ID should be \"UTC\"", shortId, resultShort.getID());

        // 5. Verify that the converter is not invoked for these simple cases
        Mockito.verifyNoInteractions(mockConverter);
    }
}
