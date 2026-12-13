package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class BigDecimalConversions_toOffsetDateTime_7_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a BigDecimal representing epoch seconds (not milliseconds)
        BigDecimal epochSeconds = new BigDecimal("1234567890"); // 2009-02-13T23:31:30Z

        // Mock the Converter and its options so that the conversion code can obtain a ZoneId.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);

        // Act: convert the BigDecimal to an OffsetDateTime
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(epochSeconds, mockConverter);

        // Assert: the conversion yields the correct instant and UTC offset
        assertNotNull("Resulting OffsetDateTime should not be null", result);
        assertEquals("Offset should be UTC", ZoneOffset.UTC, result.getOffset());
        assertEquals("Epoch second should match the BigDecimal value",
                1234567890L, result.toInstant().getEpochSecond());

        // Verify that the converter was only used to obtain its options (no further delegation)
        Mockito.verify(mockConverter).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
