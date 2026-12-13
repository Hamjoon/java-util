package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDate_12_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a known epoch‑millisecond value
        long epochMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        Long sourceLong = epochMillis;               // source that toLong can handle directly
        Date expected = new Date(epochMillis);

        // A mock Converter is supplied because the method signature requires it,
        // but the implementation of toLong for a Long does not invoke the converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Date actual = ZonedDateTimeConversions.toDate(sourceLong, mockConverter);

        // Assert – the returned Date has the correct time and is a distinct instance
        assertEquals("The Date should represent the supplied epoch milliseconds", expected, actual);
        assertNotSame("The returned Date should be a new instance, not the same reference", expected, actual);
    }
}
