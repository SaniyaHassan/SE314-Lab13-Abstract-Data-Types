/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    //   a fresh instance
    //     has no vertices, and therefore no edges either
    //
    //   add(vertex)
    //     the graph does not have the vertex yet, the graph already has it
    //     the graph is empty, the graph already has other vertices
    //     observe the return value and vertices()
    //
    //   set(source, target, weight)
    //     weight > 0, edge absent: the edge is added
    //     weight > 0, edge present: the weight is replaced
    //     weight = 0, edge present: the edge is removed
    //     weight = 0, edge absent: nothing changes
    //     endpoints: both already vertices, neither one a vertex, one of them
    //     source equals target, so the edge is a self loop
    //     direction: setting a -> b must not create b -> a
    //     return value: the previous weight, zero when there was no edge
    //
    //   remove(vertex)
    //     the graph has the vertex, the graph does not have it
    //     the vertex has no edges, only outgoing edges, only incoming edges,
    //       both kinds
    //     observe the return value, vertices(), sources() and targets()
    //
    //   vertices()
    //     zero vertices, one vertex, several vertices
    //
    //   sources(target), targets(source)
    //     the vertex has no such edges, one such edge, several
    //     the label is not a vertex of the graph at all

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testInitialGraphHasNoEdges() {
        Graph<String> graph = emptyInstance();
        assertEquals("expected no sources", Collections.emptyMap(), graph.sources("a"));
        assertEquals("expected no targets", Collections.emptyMap(), graph.targets("a"));
    }

    @Test
    public void testAddNewVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected add of a new vertex to return true", graph.add("a"));
        assertEquals("expected the vertex to be in the graph",
                new HashSet<>(Collections.singletonList("a")), graph.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse("expected add of an existing vertex to return false", graph.add("a"));
        assertEquals("expected the duplicate not to be added",
                new HashSet<>(Collections.singletonList("a")), graph.vertices());
    }

    @Test
    public void testAddSeveralVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        graph.add("c");
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("b");
        expected.add("c");
        assertEquals("expected all three vertices", expected, graph.vertices());
    }

    @Test
    public void testSetNewEdgeReturnsZero() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertEquals("expected no previous weight", 0, graph.set("a", "b", 3));
        assertEquals("expected the edge to be there",
                Collections.singletonMap("b", 3), graph.targets("a"));
    }

    @Test
    public void testSetAddsMissingVertices() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("b");
        assertEquals("expected set to add both endpoints", expected, graph.vertices());
    }

    @Test
    public void testSetExistingEdgeUpdatesWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        assertEquals("expected the previous weight back", 3, graph.set("a", "b", 7));
        assertEquals("expected the weight to be replaced, not added twice",
                Collections.singletonMap("b", 7), graph.targets("a"));
    }

    @Test
    public void testSetWeightZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        assertEquals("expected the previous weight back", 3, graph.set("a", "b", 0));
        assertEquals("expected the edge to be gone",
                Collections.emptyMap(), graph.targets("a"));
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("b");
        assertEquals("expected the vertices to stay", expected, graph.vertices());
    }

    @Test
    public void testSetWeightZeroOnMissingEdge() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertEquals("expected zero when there was no edge", 0, graph.set("a", "b", 0));
        assertEquals("expected the graph to be unchanged",
                new HashSet<>(Collections.singletonList("a")), graph.vertices());
    }

    @Test
    public void testSetEdgeIsDirected() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        assertEquals("expected an edge from a to b",
                Collections.singletonMap("b", 3), graph.targets("a"));
        assertEquals("expected no edge from b to a",
                Collections.emptyMap(), graph.targets("b"));
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "a", 5);
        assertEquals("expected a to be the only vertex",
                new HashSet<>(Collections.singletonList("a")), graph.vertices());
        assertEquals("expected a to be its own target",
                Collections.singletonMap("a", 5), graph.targets("a"));
        assertEquals("expected a to be its own source",
                Collections.singletonMap("a", 5), graph.sources("a"));
    }

    @Test
    public void testRemoveVertexWithoutEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertTrue("expected remove of an existing vertex to return true", graph.remove("a"));
        assertEquals("expected only b to be left",
                new HashSet<>(Collections.singletonList("b")), graph.vertices());
    }

    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse("expected remove of a missing vertex to return false", graph.remove("z"));
        assertEquals("expected the graph to be unchanged",
                new HashSet<>(Collections.singletonList("a")), graph.vertices());
    }

    @Test
    public void testRemoveVertexRemovesItsEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);   // outgoing from b's point of view: incoming
        graph.set("b", "c", 4);   // outgoing from b
        assertTrue("expected b to be removed", graph.remove("b"));
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("c");
        assertEquals("expected a and c to be left", expected, graph.vertices());
        assertEquals("expected the edge into b to be gone",
                Collections.emptyMap(), graph.targets("a"));
        assertEquals("expected the edge out of b to be gone",
                Collections.emptyMap(), graph.sources("c"));
    }

    @Test
    public void testTargetsSeveralEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        graph.set("a", "c", 4);
        graph.set("d", "a", 5);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 3);
        expected.put("c", 4);
        assertEquals("expected only the edges leaving a", expected, graph.targets("a"));
    }

    @Test
    public void testSourcesSeveralEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("b", "a", 3);
        graph.set("c", "a", 4);
        graph.set("a", "d", 5);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 3);
        expected.put("c", 4);
        assertEquals("expected only the edges entering a", expected, graph.sources("a"));
    }

    @Test
    public void testSourcesAndTargetsOfUnknownLabel() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        assertEquals("expected no sources for a label that is not a vertex",
                Collections.emptyMap(), graph.sources("z"));
        assertEquals("expected no targets for a label that is not a vertex",
                Collections.emptyMap(), graph.targets("z"));
    }

}
