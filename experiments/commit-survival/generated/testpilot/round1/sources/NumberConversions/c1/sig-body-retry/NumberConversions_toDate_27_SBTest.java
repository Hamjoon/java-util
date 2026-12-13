package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_SBTest {

    @Test
    public void testToDateFromNumber() {
        // Arrange – a known epoch millisecond value wrapped in a Number.
        Long expectedMillis = 1_640_995_200_000L; // 2022‑01‑01 00:00:00 UTC

        // The Converter is not needed for a Number source, but we provide a mock
        // to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test with a Number source.
        Date actualDate = NumberConversions.toDate(expectedMillis, mockConverter);

        // Assert – the returned Date must wrap the long value supplied.
        assertNotNull("Resulting Date should not be null", actualDate);
        assertEquals("Date should represent the supplied epoch milliseconds",
                     expectedMillis.longValue(), actualDate.getTime());

        // Verify that the converter was never invoked, because the source is already a Number.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
