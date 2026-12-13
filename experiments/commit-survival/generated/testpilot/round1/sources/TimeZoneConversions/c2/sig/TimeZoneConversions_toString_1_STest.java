package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toString(Object, Converter)}.
 */
public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: a known TimeZone and a mock Converter (which should not be used)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the TimeZone to a String
        String result = TimeZoneConversions.toString(tz, mockConverter);

        // Assert: the result should be the TimeZone ID and the converter should remain untouched
        assertEquals("America/New_York", result);
        Mockito.verifyNoInteractions(mockConverter);

        // Additional check: passing null should return null (no NPE)
        assertNull(TimeZoneConversions.toString(null, mockConverter));
    }
}
