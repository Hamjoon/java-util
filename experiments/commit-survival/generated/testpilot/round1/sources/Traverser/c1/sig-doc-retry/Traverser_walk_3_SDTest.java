package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

import java.util.*;

public class Traverser_walk_3_SDTest {

    /** Simple POJO used to build an object graph for traversal. */
    static class Node {
        String name;
        Node child;
        List<String> list;
        Map<String, Node> map;

        Node(String name, Node child) {
            this.name = name;
            this.child = child;
        }
    }

    @Test
    public void testWalk() {
        // ----- build a modest object graph -------------------------------------------------
        Node child = new Node("child", null);
        Node root = new Node("root", child);

        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        root.list = list;                     // list will be skipped

        Node grandChild = new Node("grandchild", null);
        Map<String, Node> map = new HashMap<>();
        map.put("c", grandChild);
        root.map = map;                       // map and its entries should be visited

        // ----- define classes to skip (ArrayList) -----------------------------------------
        Class<?>[] skip = new Class<?>[]{ArrayList.class};

        // ----- mock a Visitor -------------------------------------------------------------
        Visitor visitor = mock(Visitor.class);
        // Traverser.Visitor.visit(Object, Traverser.Path) returns boolean.
        // Always continue traversal.
        when(visitor.visit(any(), any())).thenReturn(true);

        // ----- execute the traversal -------------------------------------------------------
        Traverser traverser = new Traverser();
        traverser.walk(root, skip, visitor);

        // ----- capture all objects the visitor was asked to visit -------------------------
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        // capture the first argument (the visited object); the second argument (Path) is ignored.
        verify(visitor, atLeastOnce()).visit(captor.capture(), any());

        List<Object> visited = captor.getAllValues();

        // ----- assertions -----------------------------------------------------------------
        // root, child and grandChild must have been visited
        assertThat(visited, Matchers.hasItem(root));
        assertThat(visited, Matchers.hasItem(child));
        assertThat(visited, Matchers.hasItem(grandChild));

        // the ArrayList instance must NOT have been visited because its class was skipped
        assertThat(visited, Matchers.not(Matchers.hasItem(list)));
    }
}
