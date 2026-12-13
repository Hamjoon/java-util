package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests the {@code BigDecimalConversions.toDate(Object, Converter)} method.
 * The test verifies that when a {@link java.util.Date} instance is supplied as the source
 * object, the method returns an equal {@link java.util.Date} without invoking the
 * {@link Converter} argument.
 */
public class BigDecimalConversions_toDate_10_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known Date instance and a mock Converter that should not be used.
        Date source = new Date(1_632_024_800_000L); // 2021‑10‑01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        Date result = BigDecimalConversions.toDate(source, mockConverter);

        // Assert: the returned Date must be equal to the source Date.
        assertEquals("The converted Date should be equal to the original Date", source, result);

        // Verify that the Converter was never called – the conversion should be a direct pass‑through.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
