package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import java.time.Instant;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // Arrange – create a mock Converter that pretends to convert any input to a known Instant.
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act – invoke the method under test.
        Object dummyInput = "does-not-matter";
        Date result = InstantConversions.toDate(dummyInput, mockConverter);

        // Assert – the returned Date must represent the mocked epoch milliseconds.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should contain the mocked epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was called exactly once with the supplied input and Instant.class.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummyInput, Instant.class);
    }
}
