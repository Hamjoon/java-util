package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class Traverser_walk_3_SBTest {

    /** Simple POJO used for building an object graph */
    public static class Node {
        String name;
        Node child;
        int[] numbers;
        List<Object> list;
        Map<String, Object> map;

        Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testWalk() {
        // Build object graph
        Node root = new Node("root");
        Node child = new Node("child");
        root.child = child;

        // primitive array – should be visited as an object but its elements are ignored
        root.numbers = new int[]{1, 2, 3};

        // collection containing a String (to be skipped) and an Integer (to be visited)
        List<Object> list = new ArrayList<>();
        list.add("skipMe");          // String – will be in skip list
        list.add(42);                // Integer – should be visited
        root.list = list;

        // map containing a String key (ignored by Traverser) and a Node value
        Node mapNode = new Node("mapNode");
        Map<String, Object> map = new HashMap<>();
        map.put("key", mapNode);
        root.map = map;

        // Visitor mock
        Visitor visitor = mock(Visitor.class);

        // Traverser instance
        Traverser traverser = new Traverser();

        // Walk the graph, skipping String.class
        traverser.walk(root, new Class<?>[]{String.class}, visitor);

        // Capture all objects passed to visitor.process(...)
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, atLeastOnce()).process(captor.capture());
        List<Object> visited = captor.getAllValues();

        // Expected objects (order is not guaranteed)
        assertThat(visited, hasItems(
                root,                     // root node
                child,                    // child node
                mapNode,                  // node inside map
                list,                     // the List itself
                map,                      // the Map itself
                42                        // Integer from the list
        ));

        // Ensure that no String instance was visited (they are in the skip list)
        for (Object o : visited) {
            assertFalse("String instance should be skipped", o instanceof String);
        }

        // Ensure that the primitive array object itself was visited
        assertThat(visited, hasItem(root.numbers));
    }
}
