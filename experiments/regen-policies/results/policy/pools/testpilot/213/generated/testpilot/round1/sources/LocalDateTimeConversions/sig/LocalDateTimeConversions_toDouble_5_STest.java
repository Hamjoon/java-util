package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toDouble(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known epoch moment (1970‑01‑01T00:00:00) in UTC
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);

        // Mock a Converter that returns UTC as its time‑zone
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act: convert the LocalDateTime to a double
        double result = LocalDateTimeConversions.toDouble(epoch, mockConverter);

        // Assert: the double representation should be 0.0 (seconds since epoch)
        assertEquals("Conversion of epoch LocalDateTime should yield 0.0 seconds", 0.0, result, 1e-9);
    }
}
