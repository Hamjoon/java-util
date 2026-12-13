package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentNavigableMapNullSafe_tailMap_9_SBTest {

    @Test
    public void testTailMap() {
        // Arrange – create a mock delegate map and a mock result map
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<String, Integer> delegate = mock(ConcurrentNavigableMap.class);
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<String, Integer> expectedTail = mock(ConcurrentNavigableMap.class);

        // The delegate should return the expected map when tailMap(key, true) is called
        when(delegate.tailMap("b", true)).thenReturn(expectedTail);

        // Create the wrapper that we are testing
        ConcurrentNavigableMapNullSafe<String, Integer> wrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(delegate);

        // Act – invoke the method under test
        ConcurrentNavigableMap<String, Integer> actualTail = wrapper.tailMap("b");

        // Assert – the wrapper must return exactly the map supplied by the delegate
        assertSame("tailMap should return the delegate's tail map view", expectedTail, actualTail);

        // Verify that the wrapper delegated to tailMap(key, true) exactly once
        verify(delegate, times(1)).tailMap("b", true);
        verifyNoMoreInteractions(delegate);
    }
}
