package com.cedarsoftware.util.convert;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StringConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – create a mock Converter that simply returns the supplied Integer value
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("123", Integer.class)).thenReturn(123);
        when(mockConverter.convert("7", Integer.class)).thenReturn(7);
        when(mockConverter.convert(null, Integer.class)).thenReturn(0);

        // Act – convert a String representation of a number
        AtomicInteger fromString = StringConversions.toAtomicInteger("123", mockConverter);
        // Act – convert another String representation of a number
        AtomicInteger fromIntegerString = StringConversions.toAtomicInteger("7", mockConverter);
        // Act – convert a null reference (should yield 0)
        AtomicInteger fromNull = StringConversions.toAtomicInteger(null, mockConverter);

        // Assert – verify the AtomicInteger values are as expected
        assertThat(fromString.get(), is(123));
        assertThat(fromIntegerString.get(), is(7));
        assertThat(fromNull.get(), is(0));

        // Verify that the mock Converter was invoked exactly once for each call with the correct arguments
        verify(mockConverter, times(1)).convert("123", Integer.class);
        verify(mockConverter, times(1)).convert("7", Integer.class);
        verify(mockConverter, times(1)).convert(null, Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
