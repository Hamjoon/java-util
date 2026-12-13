package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // ----- case 1: throwable with a cause -----
        Exception cause = new Exception("inner cause message");
        RuntimeException withCause = new RuntimeException("outer exception message", cause);

        // Converter is not used by the implementation, but we pass a mock to satisfy the signature
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        Map<String, Object> resultWithCause = ThrowableConversions.toMap(withCause, mockConverter);

        // Verify required keys are present
        assertThat(resultWithCause, allOf(
                hasKey(ThrowableConversions.CLASS),
                hasKey(ThrowableConversions.MESSAGE),
                hasKey(ThrowableConversions.CAUSE),
                hasKey(ThrowableConversions.CAUSE_MESSAGE)
        ));

        // Verify values
        assertEquals(RuntimeException.class.getName(), resultWithCause.get(ThrowableConversions.CLASS));
        assertEquals("outer exception message", resultWithCause.get(ThrowableConversions.MESSAGE));
        assertEquals(Exception.class.getName(), resultWithCause.get(ThrowableConversions.CAUSE));
        assertEquals("inner cause message", resultWithCause.get(ThrowableConversions.CAUSE_MESSAGE));

        // ----- case 2: throwable without a cause -----
        IllegalArgumentException withoutCause = new IllegalArgumentException("no cause here");

        Map<String, Object> resultWithoutCause = ThrowableConversions.toMap(withoutCause, mockConverter);

        // Verify required keys are present and cause‑related keys are absent
        assertThat(resultWithoutCause, allOf(
                hasKey(ThrowableConversions.CLASS),
                hasKey(ThrowableConversions.MESSAGE)
        ));
        assertThat(resultWithoutCause, not(anyOf(
                hasKey(ThrowableConversions.CAUSE),
                hasKey(ThrowableConversions.CAUSE_MESSAGE)
        )));

        // Verify values
        assertEquals(IllegalArgumentException.class.getName(), resultWithoutCause.get(ThrowableConversions.CLASS));
        assertEquals("no cause here", resultWithoutCause.get(ThrowableConversions.MESSAGE));
    }
}
