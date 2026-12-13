package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link Traverser#traverse(Object, Class[], Visitor)}.
 */
public class Traverser_traverse_2_STest {

    /** Simple POJO used for building an object graph. */
    static class Node {
        String name;
        Node child;
        List<Node> list;

        Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testTraverse() {
        // Build an object graph:
        // root -> list[0] = childNode
        // root.child = childNode
        Node root = new Node("root");
        Node child = new Node("child");
        root.child = child;
        root.list = new ArrayList<>();
        root.list.add(child);

        // Record every object the Visitor receives.
        List<Object> visited = new ArrayList<>();

        // Create a Visitor implementation via a dynamic proxy so we do not need to know the exact
        // method signature of Visitor.visit(...). The proxy records the first argument of any
        // invoked method and always returns true (continue traversal) for boolean‑returning methods.
        Visitor visitor = (Visitor) Proxy.newProxyInstance(
                Visitor.class.getClassLoader(),
                new Class<?>[]{Visitor.class},
                (proxy, method, args) -> {
                    if (args != null && args.length > 0) {
                        visited.add(args[0]);
                    }
                    // Traverser expects a boolean return to decide whether to continue.
                    if (method.getReturnType() == boolean.class) {
                        return true;
                    }
                    return null;
                });

        // Skip traversing any java.util.ArrayList instances.
        // This means the list container itself is not visited and its elements are not traversed.
        Class<?>[] skip = new Class<?>[]{ArrayList.class};

        // Execute traversal
        Traverser.traverse(root, skip, visitor);

        // Verify that the root node was visited
        assertTrue("Root node should be visited", visited.contains(root));

        // Verify that the child node was visited via the direct field (not via the list)
        assertTrue("Child node should be visited", visited.contains(child));

        // Verify that the list container itself was NOT visited because it is in the skip list
        assertFalse("List container should be skipped", visited.contains(root.list));
    }
}
