package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.KeyStroke;

class GraphCanvas extends JPanel
{
	static final int WIDTH = 170;
	private static final int HEADER = 38;
	private static final int ROW = 18;
	private static final int PORT = 5;
	private static final Color BACKGROUND = new Color(30, 30, 30);
	private static final Color NODE = new Color(55, 55, 55);
	private static final Color SELECTED = new Color(255, 200, 0);

	private final Graph graph;
	private final Runnable changed;
	private final Consumer<String> selected;
	private String selection;
	private String dragNode;
	private Point dragOffset;
	private String wireFrom;
	private Point wireEnd;

	GraphCanvas(Graph graph, Runnable changed, Consumer<String> selected)
	{
		this.graph = graph;
		this.changed = changed;
		this.selected = selected;
		setBackground(BACKGROUND);
		setFocusable(true);
		MouseAdapter mouse = new Mouse();
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
		key(KeyEvent.VK_DELETE, 0, this::deleteSelection);
		key(KeyEvent.VK_BACK_SPACE, 0, this::deleteSelection);
		key(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK, this::undo);
		key(KeyEvent.VK_Z, InputEvent.META_DOWN_MASK, this::undo);
		key(KeyEvent.VK_ESCAPE, 0, () ->
		{
			wireFrom = null;
			repaint();
		});
	}

	private void key(int code, int modifiers, Runnable action)
	{
		String name = "key-" + code + "-" + modifiers;
		getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(code, modifiers), name);
		getActionMap().put(name, new AbstractAction()
		{
			@Override
			public void actionPerformed(java.awt.event.ActionEvent e)
			{
				action.run();
			}
		});
	}

	String getSelection()
	{
		return selection;
	}

	void select(String id)
	{
		selection = id;
		selected.accept(id);
		repaint();
	}

	void deleteSelection()
	{
		if (selection != null)
		{
			graph.deleteNode(selection);
			select(null);
			changed.run();
		}
	}

	void undo()
	{
		if (graph.undo())
		{
			select(null);
			changed.run();
		}
	}

	void add(String type, Point at)
	{
		String id = graph.addNode(type, at.x, at.y);
		select(id);
		changed.run();
	}

	@Override
	public Dimension getPreferredSize()
	{
		int width = 800;
		int height = 600;
		for (GraphNode node : graph.nodes())
		{
			width = Math.max(width, node.getX() + WIDTH + 40);
			height = Math.max(height, node.getY() + height(node) + 40);
		}
		return new Dimension(width, height);
	}

	private static int height(GraphNode node)
	{
		return HEADER + Math.max(1, NodeCatalog.inputs(node.getType()).size()) * ROW + 6;
	}

	private static Rectangle bounds(GraphNode node)
	{
		return new Rectangle(node.getX(), node.getY(), WIDTH, height(node));
	}

	private static Point outputPort(GraphNode node)
	{
		return new Point(node.getX() + WIDTH, node.getY() + HEADER / 2);
	}

	private static Point inputPort(GraphNode node, int index)
	{
		return new Point(node.getX(), node.getY() + HEADER + index * ROW + ROW / 2);
	}

	static Color colour(String type)
	{
		if ("boolean".equals(type))
		{
			return new Color(90, 200, 90);
		}
		if ("number".equals(type))
		{
			return new Color(90, 150, 240);
		}
		if ("text".equals(type))
		{
			return new Color(240, 160, 60);
		}
		return Color.GRAY;
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		Graphics2D graphics = (Graphics2D) g;
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		List<GraphNode> nodes = graph.nodes();
		Map<String, GraphNode> byId = new TreeMap<>();
		nodes.forEach(node -> byId.put(node.getId(), node));

		graphics.setStroke(new BasicStroke(2));
		for (Wire wire : graph.wires())
		{
			GraphNode from = byId.get(wire.getFromNode());
			GraphNode to = byId.get(wire.getToNode());
			if (from == null || to == null)
			{
				continue;
			}
			int index = new ArrayList<>(NodeCatalog.inputs(to.getType()).keySet()).indexOf(wire.getToPort());
			graphics.setColor(colour(NodeCatalog.outputType(from.getType())));
			curve(graphics, outputPort(from), inputPort(to, Math.max(0, index)));
		}
		if (wireFrom != null && wireEnd != null && byId.containsKey(wireFrom))
		{
			graphics.setColor(Color.WHITE);
			curve(graphics, outputPort(byId.get(wireFrom)), wireEnd);
		}

		for (GraphNode node : nodes)
		{
			drawNode(graphics, node);
		}
	}

	private static void curve(Graphics2D graphics, Point from, Point to)
	{
		int bend = Math.max(40, Math.abs(to.x - from.x) / 2);
		graphics.draw(new CubicCurve2D.Float(from.x, from.y, from.x + bend, from.y, to.x - bend, to.y, to.x, to.y));
	}

	private void drawNode(Graphics2D graphics, GraphNode node)
	{
		Rectangle box = bounds(node);
		graphics.setColor(NODE);
		graphics.fillRoundRect(box.x, box.y, box.width, box.height, 8, 8);
		graphics.setColor(node.getId().equals(selection) ? SELECTED : Color.DARK_GRAY);
		graphics.setStroke(new BasicStroke(node.getId().equals(selection) ? 2 : 1));
		graphics.drawRoundRect(box.x, box.y, box.width, box.height, 8, 8);
		graphics.setColor(Color.WHITE);
		graphics.drawString(node.getId(), box.x + 8, box.y + 15);
		graphics.setColor(Color.LIGHT_GRAY);
		graphics.drawString(node.getType(), box.x + 8, box.y + 31);

		String output = NodeCatalog.outputType(node.getType());
		if (output != null)
		{
			Point port = outputPort(node);
			graphics.setColor(colour(output));
			graphics.fillOval(port.x - PORT, port.y - PORT, PORT * 2, PORT * 2);
		}
		int index = 0;
		for (Map.Entry<String, String> input : NodeCatalog.inputs(node.getType()).entrySet())
		{
			Point port = inputPort(node, index++);
			graphics.setColor(colour(input.getValue()));
			graphics.fillOval(port.x - PORT, port.y - PORT, PORT * 2, PORT * 2);
			graphics.setColor(Color.LIGHT_GRAY);
			graphics.drawString(input.getKey(), port.x + 10, port.y + 4);
		}
	}

	private GraphNode nodeAt(Point point)
	{
		List<GraphNode> nodes = graph.nodes();
		for (int i = nodes.size() - 1; i >= 0; i--)
		{
			if (bounds(nodes.get(i)).contains(point))
			{
				return nodes.get(i);
			}
		}
		return null;
	}

	private GraphNode outputAt(Point point)
	{
		for (GraphNode node : graph.nodes())
		{
			if (NodeCatalog.outputType(node.getType()) != null && outputPort(node).distance(point) <= PORT + 3)
			{
				return node;
			}
		}
		return null;
	}

	private String[] inputAt(Point point)
	{
		for (GraphNode node : graph.nodes())
		{
			int index = 0;
			for (String port : NodeCatalog.inputs(node.getType()).keySet())
			{
				if (inputPort(node, index++).distance(point) <= PORT + 3)
				{
					return new String[]{node.getId(), port};
				}
			}
		}
		return null;
	}

	private JPopupMenu addMenu(Point at)
	{
		JPopupMenu menu = new JPopupMenu();
		Map<String, JMenu> groups = new TreeMap<>();
		for (String type : NodeCatalog.types())
		{
			int dot = type.indexOf('.');
			String group = dot < 0 ? "constant" : type.substring(0, dot);
			JMenuItem item = new JMenuItem(type);
			item.addActionListener(e -> add(type, at));
			groups.computeIfAbsent(group, JMenu::new).add(item);
		}
		groups.values().forEach(menu::add);
		return menu;
	}

	private class Mouse extends MouseAdapter
	{
		@Override
		public void mousePressed(MouseEvent e)
		{
			requestFocusInWindow();
			Point point = e.getPoint();
			if (e.isPopupTrigger())
			{
				popup(e);
				return;
			}
			GraphNode output = outputAt(point);
			if (output != null)
			{
				wireFrom = output.getId();
				wireEnd = point;
				return;
			}
			String[] input = inputAt(point);
			if (input != null)
			{
				for (Wire wire : graph.wires())
				{
					if (wire.getToNode().equals(input[0]) && wire.getToPort().equals(input[1]))
					{
						graph.disconnect(input[0], input[1]);
						wireFrom = wire.getFromNode();
						wireEnd = point;
						changed.run();
						return;
					}
				}
			}
			GraphNode node = nodeAt(point);
			select(node == null ? null : node.getId());
			if (node != null)
			{
				dragNode = node.getId();
				dragOffset = new Point(point.x - node.getX(), point.y - node.getY());
			}
		}

		@Override
		public void mouseDragged(MouseEvent e)
		{
			if (wireFrom != null)
			{
				wireEnd = e.getPoint();
				repaint();
			}
			else if (dragNode != null)
			{
				graph.move(dragNode, Math.max(0, e.getX() - dragOffset.x), Math.max(0, e.getY() - dragOffset.y));
				revalidate();
				repaint();
			}
		}

		@Override
		public void mouseReleased(MouseEvent e)
		{
			if (e.isPopupTrigger())
			{
				popup(e);
				return;
			}
			if (wireFrom != null)
			{
				String[] input = inputAt(e.getPoint());
				if (input != null)
				{
					graph.connect(wireFrom, input[0], input[1]);
				}
				wireFrom = null;
				changed.run();
			}
			else if (dragNode != null)
			{
				changed.run();
			}
			dragNode = null;
			repaint();
		}

		private void popup(MouseEvent e)
		{
			GraphNode node = nodeAt(e.getPoint());
			if (node == null)
			{
				addMenu(e.getPoint()).show(GraphCanvas.this, e.getX(), e.getY());
				return;
			}
			select(node.getId());
			JPopupMenu menu = new JPopupMenu();
			JMenuItem delete = new JMenuItem("Delete node");
			delete.addActionListener(event -> deleteSelection());
			menu.add(delete);
			menu.show(GraphCanvas.this, e.getX(), e.getY());
		}
	}
}
