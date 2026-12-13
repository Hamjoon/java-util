package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a known instant (2020‑01‑01T00:00:00Z)
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        // Mock a Converter that will be used by OffsetDateTimeConversions#toLong internally.
        // The real implementation of toLong eventually asks the Converter to convert the
        // supplied object to a Long. We therefore stub that behaviour.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   // Simulate the conversion that OffsetDateTimeConversions would perform:
                   if (from instanceof OffsetDateTime) {
                       return ((OffsetDateTime) from).toInstant().toEpochMilli();
                   }
                   // Fallback – let the mock return null for unexpected types.
                   return null;
               });

        // Act – invoke the method under test.
        Date result = OffsetDateTimeConversions.toDate(odt, mockConverter);

        // Assert – the Date should represent the same instant as the original OffsetDateTime.
        assertNotNull("Resulting Date must not be null", result);
        assertEquals("Date epoch milliseconds should match the OffsetDateTime instant",
                     expectedMillis, result.getTime());

        // Verify that the mock Converter was indeed consulted.
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.eq(odt), Mockito.eq(Long.class));
    }
}
