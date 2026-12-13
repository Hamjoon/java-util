package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.time.Duration;

public class DurationConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // Create a mock Converter that simply returns the supplied argument.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // 1. Duration of 1500 milliseconds should become 1.5 seconds.
        Duration durMillis = Duration.ofMillis(1500);
        BigDecimal bdFromMillis = DurationConversions.toBigDecimal(durMillis, mockConverter);
        // Use compareTo to ignore scale differences (e.g., 1.5 vs 1.500000000)
        assertEquals(0, bdFromMillis.compareTo(new BigDecimal("1.5")));

        // 2. Duration of 2 seconds should become 2.
        Duration durSeconds = Duration.ofSeconds(2);
        BigDecimal bdFromSeconds = DurationConversions.toBigDecimal(durSeconds, mockConverter);
        assertEquals(0, bdFromSeconds.compareTo(BigDecimal.valueOf(2)));
    }
}
