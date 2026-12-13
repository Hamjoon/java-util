package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.OffsetDateTimeConversions;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class OffsetDateTimeConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known OffsetDateTime
        Instant expectedInstant = Instant.ofEpochSecond(1_234_567L, 890_000_000);
        OffsetDateTime odt = OffsetDateTime.ofInstant(expectedInstant, ZoneOffset.UTC);

        // Prepare a mock Converter that records the Instant it receives
        final Instant[] capturedInstant = new Instant[1];
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expectedResult = new BigDecimal("1234567.89");
        Mockito.when(mockConverter.convert(any(Instant.class), eq(BigDecimal.class)))
               .thenAnswer(invocation -> {
                   capturedInstant[0] = invocation.getArgument(0);
                   @SuppressWarnings("unchecked")
                   BigDecimal result = (BigDecimal) expectedResult;
                   return result;
               });

        // Act – invoke the method under test
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(odt, mockConverter);

        // Assert – the returned value is the one supplied by the mock
        assertThat(actual, is(expectedResult));

        // Assert – the Instant passed to the Converter is exactly the one from the OffsetDateTime
        assertNotNull("Converter should have been called with an Instant", capturedInstant[0]);
        assertThat(capturedInstant[0], is(expectedInstant));
    }
}
