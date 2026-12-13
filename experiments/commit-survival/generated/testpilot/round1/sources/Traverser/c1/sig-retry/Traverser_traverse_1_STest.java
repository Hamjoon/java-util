package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Traverser#traverse(Object, Visitor)}.
 */
public class Traverser_traverse_1_STest {

    @Test
    public void testTraverse() {
        // Build a small object graph: List -> Map -> (key, value) and an Integer element.
        List<Object> root = new ArrayList<>();
        Map<String, Object> innerMap = new HashMap<>();
        innerMap.put("key", "value");
        root.add(innerMap);
        root.add(42);

        // Create a mock Visitor that always returns true (continue traversal).
        Visitor visitor = Mockito.mock(Visitor.class);
        // The Visitor interface defines: boolean visit(Object o, Traverser.Path path)
        Mockito.when(visitor.visit(Mockito.any(), Mockito.any())).thenReturn(true);

        // Execute traversal.
        Traverser.traverse(root, visitor);

        // Capture all objects the visitor was asked to visit (first argument of visit()).
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(visitor, Mockito.atLeastOnce())
               .visit(captor.capture(), Mockito.any());

        List<Object> visited = captor.getAllValues();

        // Verify that the traversal visited the expected nodes.
        assertThat("Root list should be visited", visited, Matchers.hasItem(root));
        assertThat("Inner map should be visited", visited, Matchers.hasItem(innerMap));
        assertThat("Map key should be visited", visited, Matchers.hasItem("key"));
        assertThat("Map value should be visited", visited, Matchers.hasItem("value"));
        assertThat("Integer element should be visited", visited, Matchers.hasItem(42));

        // Ensure no extra unexpected null visits.
        assertThat("No null objects should be visited", visited, Matchers.not(Matchers.hasItem(null)));
    }
}
