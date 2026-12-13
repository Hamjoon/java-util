package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_SBDUTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>When the key is absent, the mapping function is invoked exactly once,
     *       receives the original key (preserving case), and its result is stored.</li>
     *   <li>When the key is already present (ignoring case), the mapping function is not
     *       invoked and the existing value is returned.</li>
     * </ul>
     */
    @Test
    public void testComputeIfAbsent() {
        // --------------------------------------------------------------------
        // Scenario 1 – key absent: mapping function should be called and receive
        // the original key (case‑preserved).
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // a simple Function implementation that records the argument it receives
        class CapturingFunction implements Function<String, Integer> {
            String receivedKey = null;
            @Override
            public Integer apply(String k) {
                receivedKey = k;          // capture the key
                return 42;                // arbitrary value to store
            }
        }

        CapturingFunction func = new CapturingFunction();

        Integer computed = map.computeIfAbsent("TeSt", func);

        // mapping function must have been invoked and returned the value
        assertEquals(Integer.valueOf(42), computed);
        // the map must now contain the entry (case‑insensitive lookup)
        assertEquals(Integer.valueOf(42), map.get("test"));
        // the function must have received the original key, not a transformed one
        assertEquals("TeSt", func.receivedKey);

        // --------------------------------------------------------------------
        // Scenario 2 – key already present (different case): mapping function
        // must NOT be invoked and the existing value must be returned.
        // --------------------------------------------------------------------
        map.put("Another", 5); // insert with mixed case

        @SuppressWarnings("unchecked")
        Function<String, Integer> mockFunc = (Function<String, Integer>) Mockito.mock(Function.class);

        Integer existing = map.computeIfAbsent("ANOTHER", mockFunc);

        // existing value should be returned unchanged
        assertEquals(Integer.valueOf(5), existing);
        // map still contains the original value
        assertEquals(Integer.valueOf(5), map.get("another"));
        // verify that the mock mapping function was never called
        Mockito.verifyZeroInteractions(mockFunc);
    }
}
