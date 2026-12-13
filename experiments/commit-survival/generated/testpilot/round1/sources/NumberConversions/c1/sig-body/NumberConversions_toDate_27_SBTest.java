package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_SBTest {

    @Test
    public void testToDate() {
        // Arrange – create a mock Converter that pretends to convert any input to a known epoch millisecond value.
        Converter mockConverter = Mockito.mock(Converter.class);
        long expectedMillis = 1_640_995_200_000L; // 2022‑01‑01 00:00:00 UTC
        // The real NumberConversions implementation asks the Converter for a Long value.
        // We therefore stub the convert method for a request of Long.class.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act – invoke the method under test.
        Date actualDate = NumberConversions.toDate("any input", mockConverter);

        // Assert – the returned Date must wrap the long value supplied by the mock.
        assertNotNull("Resulting Date should not be null", actualDate);
        assertEquals("Date should represent the mocked epoch milliseconds",
                     expectedMillis, actualDate.getTime());
    }
}
