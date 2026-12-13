package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class VoidConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean() {
        // Arrange – a mock Converter that will be used only for a custom type
        @SuppressWarnings("unchecked")
        Converter<Boolean> mockConverter = (Converter<Boolean>) Mockito.mock(Converter.class);
        // For any conversion request that reaches the mock, return Boolean.TRUE
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);

        // 1. Null input should yield the primitive default: false
        assertThat(VoidConversions.toBoolean(null, mockConverter), is(false));

        // 2. Direct Boolean values are returned unchanged
        assertThat(VoidConversions.toBoolean(Boolean.TRUE, mockConverter), is(true));
        assertThat(VoidConversions.toBoolean(Boolean.FALSE, mockConverter), is(false));

        // 3. Common true‑ish strings
        assertThat(VoidConversions.toBoolean("true", mockConverter), is(true));
        assertThat(VoidConversions.toBoolean("TRUE", mockConverter), is(true));
        assertThat(VoidConversions.toBoolean("yes", mockConverter), is(true));
        assertThat(VoidConversions.toBoolean("1", mockConverter), is(true));

        // 4. Common false‑ish strings
        assertThat(VoidConversions.toBoolean("false", mockConverter), is(false));
        assertThat(VoidConversions.toBoolean("FALSE", mockConverter), is(false));
        assertThat(VoidConversions.toBoolean("no", mockConverter), is(false));
        assertThat(VoidConversions.toBoolean("0", mockConverter), is(false));
        assertThat(VoidConversions.toBoolean("random", mockConverter), is(false));

        // 5. Numeric values
        assertThat(VoidConversions.toBoolean(Integer.valueOf(1), mockConverter), is(true));
        assertThat(VoidConversions.toBoolean(Long.valueOf(1L), mockConverter), is(true));
        assertThat(VoidConversions.toBoolean(Double.valueOf(1.0), mockConverter), is(true));

        assertThat(VoidConversions.toBoolean(Integer.valueOf(0), mockConverter), is(false));
        assertThat(VoidConversions.toBoolean(Long.valueOf(0L), mockConverter), is(false));
        assertThat(VoidConversions.toBoolean(Double.valueOf(0.0), mockConverter), is(false));

        // 6. A type that VoidConversions does not recognise directly – the mock should be invoked
        class CustomType {}
        CustomType custom = new CustomType();

        // The mock is set up to return Boolean.TRUE for any conversion request,
        // so the result should be true and the mock should have been called exactly once.
        assertThat(VoidConversions.toBoolean(custom, mockConverter), is(true));
        verify(mockConverter, times(1)).convert(eq(custom), eq(Boolean.class));
    }
}
