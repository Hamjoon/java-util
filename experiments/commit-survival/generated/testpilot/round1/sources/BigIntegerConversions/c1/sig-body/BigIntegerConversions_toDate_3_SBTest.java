package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import java.util.Date;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class BigIntegerConversions_toDate_3_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter that will return a known Instant
        Converter mockConverter = mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochMilli(1_234_567_890L);
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(expectedInstant);

        // Act: invoke the method under test
        Object dummyInput = new Object(); // the actual value is irrelevant – the mock handles it
        Date result = BigIntegerConversions.toDate(dummyInput, mockConverter);

        // Assert: the Date should correspond to the Instant supplied by the mock
        Date expectedDate = Date.from(expectedInstant);
        assertThat(result, is(equalTo(expectedDate)));

        // Verify that the converter was asked to convert the same input to an Instant
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(Instant.class));
    }
}
