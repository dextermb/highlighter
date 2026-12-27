package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import java.awt.Point;
import java.awt.Rectangle;

final class NodeLayout
{
	static final int WIDTH = 180;
	static final int HEADER = 28;
	static final int PAD = 8;
	static final int ROW = 24;

	private NodeLayout()
	{
	}

	static int portRows(Graph graph, GraphNode node)
	{
		int inputs = graph.inputs(node.getId()).size();
		return Math.max(inputs, NodeCatalog.outputType(node.getType()) != null ? 1 : 0);
	}

	static int height(Graph graph, GraphNode node)
	{
		int rows = portRows(graph, node) + node.getSettings().size();
		return HEADER + PAD + Math.max(1, rows) * ROW + PAD;
	}

	static Rectangle bounds(Graph graph, GraphNode node)
	{
		return new Rectangle(node.getX(), node.getY(), WIDTH, height(graph, node));
	}

	static int rowY(GraphNode node, int row)
	{
		return node.getY() + HEADER + PAD + row * ROW;
	}

	static Point outputPort(GraphNode node)
	{
		return new Point(node.getX() + WIDTH, rowY(node, 0) + ROW / 2);
	}

	static Point inputPort(GraphNode node, int index)
	{
		return new Point(node.getX(), rowY(node, index) + ROW / 2);
	}
}
