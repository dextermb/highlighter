package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.filter.NodeCatalog;
import com.dextermb.highlighter.ui.Icons;
import com.dextermb.highlighter.ui.Theme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler;
import javax.swing.border.EmptyBorder;

class GraphCanvas extends JPanel implements Scrollable
{
	static final int WIDTH = NodeLayout.WIDTH;
	static final double MIN_ZOOM = 0.5;
	static final double MAX_ZOOM = 2;
	private static final int HEADER = NodeLayout.HEADER;
	private static final int ROW = NodeLayout.ROW;
	private static final int PORT = 5;
	private static final int GRID = 20;
	static final String HINT = "Right-click the canvas to add a node. Drag from a port to connect. Tab selects a node.";
	static final String WIRE_HINT = "Drop the wire on a port that lights up. An output connects only to an input of its type.";
	static final String LOCKED_HINT = "The wires inside a template instance are locked. To change them, decouple the instance or edit the template.";

	interface TemplateActions
	{
		void saveAsTemplate(Set<String> ids);

		void decouple(String instance);

		boolean deletes(Set<String> ids, Set<String> partial);
	}
	private static final int HANDLE = 8;

	private final Graph graph;
	private final Runnable changed;
	private final Consumer<Set<String>> selected;
	private final Consumer<String> hint;
	private final Selection selection = new Selection();
	private Map<String, String> instanceLabels = Collections.emptyMap();
	private Set<String> staleInstances = Collections.emptySet();
	private TemplateActions templateActions;
	private double zoom = 1;
	private String pressedNode;
	private Point dragStart;
	private Point dragApplied;
	private boolean moved;
	private Point boxStart;
	private Point boxEnd;
	private boolean boxShift;
	private Set<String> boxPreview;
	private String wireFrom;
	private Point wireEnd;
	private String[] wireTarget;
	private Wire preview;
	private Wire hover;
	private boolean keyFocus;
	private boolean space;
	private Point panFrom;
	private Point panView;

	GraphCanvas(Graph graph, Runnable changed, Consumer<Set<String>> selected, Consumer<String> hint)
	{
		this.graph = graph;
		this.changed = changed;
		this.selected = selected;
		this.hint = hint;
		setBackground(Theme.FIELD);
		setFocusable(true);
		MouseAdapter mouse = new Mouse();
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
		setFocusTraversalKeysEnabled(false);
		addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusGained(FocusEvent e)
			{
				keyFocus = e.getCause() == FocusEvent.Cause.TRAVERSAL_FORWARD || e.getCause() == FocusEvent.Cause.TRAVERSAL_BACKWARD;
				repaint();
			}

			@Override
			public void focusLost(FocusEvent e)
			{
				setSpace(false);
				repaint();
			}
		});
		setTransferHandler(new Drop());
		key(KeyEvent.VK_DELETE, 0, this::deleteSelection);
		key(KeyEvent.VK_BACK_SPACE, 0, this::deleteSelection);
		key(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK, this::undo);
		key(KeyEvent.VK_Z, InputEvent.META_DOWN_MASK, this::undo);
		key(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK, this::duplicateSelection);
		key(KeyEvent.VK_D, InputEvent.META_DOWN_MASK, this::duplicateSelection);
		key(KeyEvent.VK_ESCAPE, 0, this::cancel);
		key(KeyEvent.VK_TAB, 0, () -> step(true));
		key(KeyEvent.VK_TAB, InputEvent.SHIFT_DOWN_MASK, () -> step(false));
		bind("space-down", KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), () -> setSpace(true));
		bind("space-up", KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), () -> setSpace(false));
	}

	private void key(int code, int modifiers, Runnable action)
	{
		bind("key-" + code + "-" + modifiers, KeyStroke.getKeyStroke(code, modifiers), action);
	}

	private void bind(String name, KeyStroke stroke, Runnable action)
	{
		getInputMap(JComponent.WHEN_FOCUSED).put(stroke, name);
		getActionMap().put(name, new AbstractAction()
		{
			@Override
			public void actionPerformed(java.awt.event.ActionEvent e)
			{
				action.run();
			}
		});
	}

	void instances(Map<String, String> labels, Set<String> stale, TemplateActions actions)
	{
		instanceLabels = labels;
		staleInstances = stale;
		templateActions = actions;
		repaint();
	}

	void selectAll(Collection<String> ids)
	{
		select(ids);
	}

	private Map<String, InstanceFrames.Frame> frames()
	{
		Map<String, String> instances = new HashMap<>();
		for (GraphNode node : graph.nodes())
		{
			if (node.getInstance() != null)
			{
				instances.put(node.getId(), node.getInstance());
			}
		}
		if (instances.isEmpty())
		{
			return Collections.emptyMap();
		}
		FontMetrics metrics = getFontMetrics(Theme.font(Font.PLAIN, 12));
		return InstanceFrames.of(nodeBounds(), instances, instanceLabels, metrics::stringWidth);
	}

	private List<String> membersOf(String instance)
	{
		List<String> ids = new ArrayList<>();
		for (GraphNode node : graph.nodes())
		{
			if (instance.equals(node.getInstance()))
			{
				ids.add(node.getId());
			}
		}
		return ids;
	}

	private void paintFrames(Graphics2D graphics)
	{
		Set<String> chosen = selection.ids();
		for (Map.Entry<String, InstanceFrames.Frame> entry : frames().entrySet())
		{
			InstanceFrames.Frame frame = entry.getValue();
			boolean whole = chosen.containsAll(membersOf(entry.getKey()));
			boolean stale = staleInstances.contains(entry.getKey());
			Graphics2D line = (Graphics2D) graphics.create();
			line.setColor(whole ? Theme.ACCENT : Theme.HANDLE);
			line.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{6, 5}, 0));
			Rectangle box = frame.getFrame();
			line.drawRoundRect(box.x, box.y, box.width, box.height, 12, 12);
			Rectangle tab = frame.getTab();
			line.setStroke(new BasicStroke(1));
			line.setColor(Theme.NODE_HEADER);
			line.fillRoundRect(tab.x, tab.y, tab.width, tab.height + 6, 8, 8);
			line.setColor(whole ? Theme.ACCENT : Theme.HANDLE);
			line.drawRoundRect(tab.x, tab.y, tab.width, tab.height + 6, 8, 8);
			line.setColor(Theme.FIELD);
			line.fillRect(tab.x + 1, tab.y + tab.height, tab.width - 1, 6);
			Color text = stale ? Theme.WARNING : Theme.MUTED;
			Icons.link(text).paintIcon(this, line, tab.x + InstanceFrames.TAB_PAD, tab.y + (tab.height - InstanceFrames.ICON) / 2);
			line.setFont(Theme.font(Font.PLAIN, 12));
			line.setColor(text);
			line.drawString(frame.getLabel(), tab.x + InstanceFrames.TAB_PAD + InstanceFrames.ICON + InstanceFrames.GAP,
				tab.y + tab.height / 2 + line.getFontMetrics().getAscent() / 2 - 1);
			line.dispose();
		}
	}

	Set<String> getSelection()
	{
		return selection.ids();
	}

	double getZoom()
	{
		return zoom;
	}

	void setZoom(double next)
	{
		double before = zoom;
		zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, next));
		revalidate();
		repaint();
		firePropertyChange("zoom", before, zoom);
	}

	void zoomStep(int direction)
	{
		JViewport viewport = viewport();
		Point centre = new Point();
		if (viewport != null)
		{
			Rectangle visible = viewport.getViewRect();
			centre = new Point((int) visible.getCenterX(), (int) visible.getCenterY());
		}
		zoomAt(PanZoom.step(zoom, direction), centre);
	}

	private void zoomAt(double next, Point pointer)
	{
		double before = zoom;
		setZoom(next);
		JViewport viewport = viewport();
		if (viewport == null || zoom == before)
		{
			return;
		}
		Point view = PanZoom.anchor(viewport.getViewPosition(), pointer, before, zoom);
		viewport.setViewSize(getPreferredSize());
		viewport.setViewPosition(view);
	}

	private JViewport viewport()
	{
		return getParent() instanceof JViewport ? (JViewport) getParent() : null;
	}

	private void setSpace(boolean down)
	{
		space = down;
		if (panFrom == null)
		{
			setCursor(Cursor.getPredefinedCursor(down ? Cursor.MOVE_CURSOR : Cursor.DEFAULT_CURSOR));
		}
	}

	void select(String id)
	{
		select(id == null ? Collections.emptySet() : Collections.singleton(id));
	}

	private void select(Collection<String> ids)
	{
		selection.replace(ids);
		selectionChanged();
	}

	private void selectionChanged()
	{
		selected.accept(selection.ids());
		repaint();
	}

	private void step(boolean forward)
	{
		List<String> ids = new ArrayList<>();
		graph.nodes().forEach(node -> ids.add(node.getId()));
		String next = NodeNavigation.next(ids, keyFocus ? Collections.emptySet() : selection.ids(), forward);
		keyFocus = false;
		if (next == null)
		{
			if (forward)
			{
				transferFocus();
			}
			else
			{
				transferFocusBackward();
			}
			return;
		}
		show(next);
	}

	void deleteSelection()
	{
		Set<String> ids = selection.ids();
		Set<String> partial = graph.partial(ids);
		if (!partial.isEmpty() && templateActions != null && !templateActions.deletes(ids, partial))
		{
			return;
		}
		ids = selection.ids();
		if (!ids.isEmpty())
		{
			graph.deleteNodes(ids);
			select((String) null);
			changed.run();
		}
	}

	void duplicateSelection()
	{
		Set<String> ids = selection.ids();
		if (!ids.isEmpty())
		{
			select(graph.duplicate(ids, 24, 24));
			changed.run();
		}
	}

	private void disconnectAll(Collection<String> ids)
	{
		graph.disconnectAll(ids);
		changed.run();
	}

	void disconnectSelection()
	{
		disconnectAll(selection.ids());
	}

	void connect(String fromNode, String toNode, String toPort)
	{
		previewWire(null, null, null);
		if (graph.connect(fromNode, toNode, toPort))
		{
			changed.run();
		}
	}

	void disconnect(String toNode, String toPort)
	{
		previewWire(null, null, null);
		if (graph.disconnect(toNode, toPort))
		{
			changed.run();
		}
		else
		{
			hint.accept(LOCKED_HINT);
		}
	}

	void previewWire(String fromNode, String toNode, String toPort)
	{
		preview = fromNode == null ? null : new Wire(fromNode, toNode, toPort);
		repaint();
	}

	void reveal(String id)
	{
		GraphNode node = find(id);
		if (node == null)
		{
			return;
		}
		Rectangle box = bounds(node);
		box.grow(24, 24);
		scrollRectToVisible(new Rectangle((int) (box.x * zoom), (int) (box.y * zoom), (int) (box.width * zoom), (int) (box.height * zoom)));
	}

	void show(String id)
	{
		select(id);
		reveal(id);
	}

	void undo()
	{
		if (graph.undo())
		{
			select((String) null);
			changed.run();
		}
	}

	void add(String type, Point at)
	{
		String id = graph.addNode(type, Math.max(0, at.x), Math.max(0, at.y));
		select(id);
		changed.run();
	}

	Point visibleCentre()
	{
		Rectangle visible = getVisibleRect();
		return new Point((int) (visible.getCenterX() / zoom) - WIDTH / 2, (int) (visible.getCenterY() / zoom) - HEADER);
	}

	Point visibleOrigin()
	{
		Rectangle visible = getVisibleRect();
		return new Point((int) (visible.x / zoom) + 40, (int) (visible.y / zoom) + 48);
	}

	private void cancel()
	{
		if (wireFrom != null)
		{
			wireFrom = null;
			wireTarget = null;
			hint.accept(null);
			repaint();
		}
		if (boxStart != null)
		{
			boxStart = null;
			boxEnd = null;
			boxPreview = null;
			repaint();
		}
	}

	private GraphNode find(String id)
	{
		for (GraphNode node : graph.nodes())
		{
			if (node.getId().equals(id))
			{
				return node;
			}
		}
		return null;
	}

	@Override
	public Dimension getPreferredSize()
	{
		JViewport viewport = viewport();
		return PanZoom.area(content(), zoom, viewport == null ? new Dimension() : viewport.getExtentSize());
	}

	private Dimension content()
	{
		int width = 600;
		int height = 400;
		for (GraphNode node : graph.nodes())
		{
			width = Math.max(width, node.getX() + WIDTH + 80);
			height = Math.max(height, node.getY() + NodeLayout.height(graph, node) + 80);
		}
		return new Dimension(width, height);
	}

	@Override
	public Dimension getPreferredScrollableViewportSize()
	{
		return PanZoom.area(content(), zoom, new Dimension());
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction)
	{
		return 16;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction)
	{
		return 160;
	}

	@Override
	public boolean getScrollableTracksViewportWidth()
	{
		return getParent() != null && getParent().getWidth() > getPreferredSize().width;
	}

	@Override
	public boolean getScrollableTracksViewportHeight()
	{
		return getParent() != null && getParent().getHeight() > getPreferredSize().height;
	}

	private Rectangle bounds(GraphNode node)
	{
		return NodeLayout.bounds(graph, node);
	}

	private Map<String, Rectangle> nodeBounds()
	{
		Map<String, Rectangle> bounds = new LinkedHashMap<>();
		graph.nodes().forEach(node -> bounds.put(node.getId(), bounds(node)));
		return bounds;
	}

	private static int rowY(GraphNode node, int row)
	{
		return NodeLayout.rowY(node, row);
	}

	private static Point outputPort(GraphNode node)
	{
		return NodeLayout.outputPort(node);
	}

	private static Point inputPort(GraphNode node, int index)
	{
		return NodeLayout.inputPort(node, index);
	}

	private Point model(Point screen)
	{
		return new Point((int) Math.round(screen.x / zoom), (int) Math.round(screen.y / zoom));
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		Graphics2D graphics = (Graphics2D) g.create();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		Rectangle visible = getVisibleRect();
		graphics.scale(zoom, zoom);
		paintDots(graphics, visible);

		List<GraphNode> nodes = graph.nodes();
		Map<String, GraphNode> byId = new HashMap<>();
		nodes.forEach(node -> byId.put(node.getId(), node));
		Set<String> idle = GraphCheck.idle(graph);
		List<Wire> wires = graph.wires();

		paintFrames(graphics);
		Map<Wire, Point[]> ends = wireEnds(byId);
		Set<String> ids = wireFrom == null ? selection.ids() : Collections.emptySet();
		for (Map.Entry<Wire, Point[]> end : ends.entrySet())
		{
			Wire wire = end.getKey();
			WireStyle style = WireStyle.of(wire, ids, wireFrom == null ? hover : null);
			Graphics2D line = (Graphics2D) graphics.create();
			line.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, style.getOpacity()));
			line.setStroke(new BasicStroke(style.getWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			line.setColor(Theme.type(NodeCatalog.outputType(byId.get(wire.getFromNode()).getType())));
			line.draw(WireHit.curve(end.getValue()[0], end.getValue()[1]));
			line.dispose();
		}

		Set<String> chosen = boxPreview != null ? boxPreview : selection.ids();
		for (GraphNode node : nodes)
		{
			drawNode(graphics, node, idle.contains(node.getId()), chosen.contains(node.getId()), wires);
		}
		if (boxStart != null && boxEnd != null)
		{
			drawBox(graphics, SelectionBox.of(boxStart, boxEnd));
		}

		if (preview != null && byId.containsKey(preview.getFromNode()) && byId.containsKey(preview.getToNode()))
		{
			GraphNode from = byId.get(preview.getFromNode());
			GraphNode to = byId.get(preview.getToNode());
			int index = new ArrayList<>(graph.inputs(to.getId()).keySet()).indexOf(preview.getToPort());
			graphics.setColor(Theme.type(NodeCatalog.outputType(from.getType())));
			graphics.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{6, 5}, 0));
			curve(graphics, outputPort(from), inputPort(to, Math.max(0, index)));
		}

		if (hover != null && wireFrom == null && ends.containsKey(hover))
		{
			drawHandle(graphics, WireHit.middle(ends.get(hover)[0], ends.get(hover)[1]));
		}

		GraphNode source = wireFrom == null ? null : byId.get(wireFrom);
		if (source != null && wireEnd != null)
		{
			drawWireDrag(graphics, source, nodes, byId);
		}
		graphics.dispose();
		if (keyFocus && hasFocus())
		{
			Graphics2D ring = (Graphics2D) g.create();
			ring.setColor(Theme.ACCENT);
			ring.setStroke(new BasicStroke(2));
			ring.drawRect(visible.x + 1, visible.y + 1, visible.width - 3, visible.height - 3);
			ring.dispose();
		}
	}

	private Map<Wire, Point[]> wireEnds(Map<String, GraphNode> byId)
	{
		Map<Wire, Point[]> ends = new LinkedHashMap<>();
		for (Wire wire : graph.wires())
		{
			GraphNode from = byId.get(wire.getFromNode());
			GraphNode to = byId.get(wire.getToNode());
			if (from != null && to != null)
			{
				int index = new ArrayList<>(graph.inputs(to.getId()).keySet()).indexOf(wire.getToPort());
				ends.put(wire, new Point[]{outputPort(from), inputPort(to, Math.max(0, index))});
			}
		}
		return ends;
	}

	private Map<Wire, Point[]> wireEnds()
	{
		Map<String, GraphNode> byId = new HashMap<>();
		graph.nodes().forEach(node -> byId.put(node.getId(), node));
		return wireEnds(byId);
	}

	private static void drawHandle(Graphics2D graphics, Point at)
	{
		Ellipse2D circle = new Ellipse2D.Double(at.x - HANDLE, at.y - HANDLE, HANDLE * 2, HANDLE * 2);
		graphics.setColor(Theme.NODE);
		graphics.fill(circle);
		graphics.setStroke(new BasicStroke(1.5f));
		graphics.setColor(Theme.FIELD_LINE);
		graphics.draw(circle);
		graphics.setColor(Theme.TEXT);
		graphics.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		graphics.drawLine(at.x - 3, at.y - 3, at.x + 3, at.y + 3);
		graphics.drawLine(at.x + 3, at.y - 3, at.x - 3, at.y + 3);
	}

	private Wire handleAt(Point point)
	{
		Map<Wire, Point[]> ends = wireEnds();
		return hover != null && ends.containsKey(hover) && WireHit.middle(ends.get(hover)[0], ends.get(hover)[1]).distance(point) <= HANDLE + 2
			? hover : null;
	}

	private void hoverAt(Point point)
	{
		Wire next = handleAt(point);
		if (next == null && nodeAt(point) == null && outputAt(point) == null && inputAt(point) == null)
		{
			next = WireHit.at(wireEnds(), point, 6);
		}
		if (next == null ? hover != null : !next.equals(hover))
		{
			hover = next;
			repaint();
		}
	}

	private void drawBox(Graphics2D graphics, Rectangle box)
	{
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
		graphics.setColor(Theme.ACCENT);
		graphics.fill(box);
		graphics.setComposite(AlphaComposite.SrcOver);
		graphics.setStroke(new BasicStroke((float) (1 / zoom)));
		graphics.draw(box);
	}

	private void paintDots(Graphics2D graphics, Rectangle visible)
	{
		graphics.setColor(Theme.DOT);
		int left = (int) (visible.x / zoom) / GRID * GRID;
		int top = (int) (visible.y / zoom) / GRID * GRID;
		int right = (int) ((visible.x + visible.width) / zoom) + GRID;
		int bottom = (int) ((visible.y + visible.height) / zoom) + GRID;
		for (int x = left; x < right; x += GRID)
		{
			for (int y = top; y < bottom; y += GRID)
			{
				graphics.fillRect(x + GRID / 2, y + GRID / 2, 1, 1);
			}
		}
	}

	private void drawWireDrag(Graphics2D graphics, GraphNode source, List<GraphNode> nodes, Map<String, GraphNode> byId)
	{
		String outputType = NodeCatalog.outputType(source.getType());
		Color colour = Theme.type(outputType);
		for (GraphNode node : nodes)
		{
			int index = 0;
			for (Map.Entry<String, String> input : graph.inputs(node.getId()).entrySet())
			{
				Point port = inputPort(node, index++);
				if (!node.getId().equals(source.getId()) && fits(outputType, input.getValue())
					&& !graph.inner(source.getId(), node.getId()) && !graph.innerWireInto(node.getId(), input.getKey()))
				{
					ring(graphics, port, 8, colour);
				}
			}
		}
		ring(graphics, outputPort(source), 8, colour);
		Point end = wireEnd;
		if (wireTarget != null && byId.containsKey(wireTarget[0]))
		{
			GraphNode target = byId.get(wireTarget[0]);
			end = inputPort(target, new ArrayList<>(graph.inputs(target.getId()).keySet()).indexOf(wireTarget[1]));
			graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
			graphics.setColor(colour);
			graphics.fill(new Ellipse2D.Double(end.x - 16, end.y - 16, 32, 32));
			graphics.setComposite(AlphaComposite.SrcOver);
			ring(graphics, end, 11, colour);
		}
		graphics.setColor(colour);
		graphics.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{6, 5}, 0));
		curve(graphics, outputPort(source), end);
		if (wireTarget != null && byId.containsKey(wireTarget[0]))
		{
			GraphNode target = byId.get(wireTarget[0]);
			card(graphics, end, "Release to connect", NodeLabels.name(source.getType()) + " \u00b7 " + NodeLabels.output(source.getType())
				+ " to " + NodeLabels.name(target.getType()) + " \u00b7 " + NodeLabels.port(target.getType(), wireTarget[1]), colour);
		}
	}

	private static void card(Graphics2D graphics, Point at, String title, String detail, Color line)
	{
		graphics.setFont(Theme.font(Font.PLAIN, 11));
		FontMetrics small = graphics.getFontMetrics();
		int width = Math.max(150, small.stringWidth(detail) + 20);
		int x = at.x - 12;
		int y = at.y + 20;
		RoundRectangle2D box = new RoundRectangle2D.Double(x, y, width, 44, 10, 10);
		graphics.setStroke(new BasicStroke(1));
		graphics.setColor(Theme.NODE);
		graphics.fill(box);
		graphics.setColor(line);
		graphics.draw(box);
		graphics.setColor(Theme.MUTED);
		graphics.drawString(detail, x + 10, y + 35);
		graphics.setFont(Theme.font(Font.BOLD, 12));
		graphics.setColor(Theme.TEXT);
		graphics.drawString(title, x + 10, y + 18);
	}

	private static void ring(Graphics2D graphics, Point at, int radius, Color colour)
	{
		graphics.setStroke(new BasicStroke(2));
		graphics.setColor(colour);
		graphics.draw(new Ellipse2D.Double(at.x - radius, at.y - radius, radius * 2, radius * 2));
	}

	private static boolean fits(String outputType, String inputType)
	{
		return outputType != null && (outputType.equals(inputType) || NodeCatalog.ANY.equals(inputType));
	}

	private static void curve(Graphics2D graphics, Point from, Point to)
	{
		graphics.draw(WireHit.curve(from, to));
	}

	private void drawNode(Graphics2D graphics, GraphNode node, boolean idle, boolean chosen, List<Wire> wires)
	{
		int x = node.getX();
		int y = node.getY();
		int height = NodeLayout.height(graph, node);
		RoundRectangle2D box = new RoundRectangle2D.Double(x, y, WIDTH, height, 16, 16);
		if (chosen)
		{
			graphics.setColor(Theme.ACCENT);
			graphics.fill(new RoundRectangle2D.Double(x - 2, y - 2, WIDTH + 4, height + 4, 20, 20));
		}
		graphics.setColor(Theme.NODE);
		graphics.fill(box);
		graphics.setColor(Theme.NODE_HEADER);
		graphics.fill(new RoundRectangle2D.Double(x, y, WIDTH, HEADER, 16, 16));
		graphics.fillRect(x, y + HEADER - 8, WIDTH, 8);
		graphics.setStroke(new BasicStroke(idle ? 1.5f : 1));
		graphics.setColor(idle ? Theme.IDLE_BORDER : Theme.FIELD_LINE);
		graphics.draw(box);
		graphics.setStroke(new BasicStroke(1));

		Glyphs.paintCategory(graphics, CategoryGlyph.ofType(node.getType()), x + 9, y + 7, 14, Theme.MUTED);
		int right = x + WIDTH - 10;
		if (idle)
		{
			graphics.setFont(Theme.font(Font.BOLD, 11));
			String badge = "No effect";
			int badgeX = right - graphics.getFontMetrics().stringWidth(badge);
			graphics.setColor(Theme.WARNING);
			graphics.drawString(badge, badgeX, y + 18);
			paintWarning(graphics, badgeX - 14, y + 8);
			right = badgeX - 20;
		}
		graphics.setFont(Theme.font(Font.BOLD, 12));
		graphics.setColor(Theme.TEXT);
		graphics.drawString(fit(NodeLabels.name(node.getType()), graphics.getFontMetrics(), right - x - 30), x + 29, y + 18);

		graphics.setFont(Theme.font(Font.PLAIN, 12));
		FontMetrics metrics = graphics.getFontMetrics();
		String output = NodeCatalog.outputType(node.getType());
		if (output != null)
		{
			String label = NodeLabels.output(node.getType());
			graphics.setColor(Theme.MUTED);
			graphics.drawString(label, x + WIDTH - 14 - metrics.stringWidth(label), rowY(node, 0) + 16);
			boolean wired = wires.stream().anyMatch(wire -> wire.getFromNode().equals(node.getId()));
			Point port = outputPort(node);
			Glyphs.paintPort(graphics, output, port.x, port.y, PORT, wired, Theme.WINDOW);
		}
		int index = 0;
		for (Map.Entry<String, String> input : graph.inputs(node.getId()).entrySet())
		{
			Point port = inputPort(node, index);
			graphics.setColor(Theme.MUTED);
			graphics.drawString(NodeLabels.port(node.getType(), input.getKey()), x + 14, rowY(node, index) + 16);
			boolean wired = wires.stream().anyMatch(wire -> wire.getToNode().equals(node.getId()) && wire.getToPort().equals(input.getKey()));
			if (wireFrom == null || fits(wireType(), input.getValue()) || wired)
			{
				Glyphs.paintPort(graphics, input.getValue(), port.x, port.y, PORT, wired, Theme.WINDOW);
			}
			else
			{
				Graphics2D dim = (Graphics2D) graphics.create();
				dim.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
				Glyphs.paintPort(dim, input.getValue(), port.x, port.y, PORT, false, Theme.WINDOW);
				dim.dispose();
			}
			index++;
		}

		int row = NodeLayout.portRows(graph, node);
		for (Map.Entry<String, com.google.gson.JsonElement> setting : node.getSettings().entrySet())
		{
			drawSetting(graphics, x, rowY(node, row++), node.getType(), setting.getKey(), setting.getValue());
		}
	}

	private String wireType()
	{
		GraphNode source = wireFrom == null ? null : find(wireFrom);
		return source == null ? null : NodeCatalog.outputType(source.getType());
	}

	private static void paintWarning(Graphics2D graphics, int x, int y)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setColor(Theme.WARNING);
		g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		java.awt.geom.Path2D triangle = new java.awt.geom.Path2D.Double();
		triangle.moveTo(x + 6, y);
		triangle.lineTo(x + 12, y + 11);
		triangle.lineTo(x, y + 11);
		triangle.closePath();
		g.draw(triangle);
		g.drawLine(x + 6, y + 4, x + 6, y + 7);
		g.drawLine(x + 6, y + 9, x + 6, y + 9);
		g.dispose();
	}

	private static void drawSetting(Graphics2D graphics, int x, int top, String type, String key, com.google.gson.JsonElement value)
	{
		String text = value.isJsonPrimitive() ? value.getAsString() : value.toString();
		graphics.setFont(Theme.font(Font.PLAIN, 12));
		FontMetrics metrics = graphics.getFontMetrics();
		if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean())
		{
			boolean on = value.getAsBoolean();
			graphics.setColor(on ? Theme.ACCENT : Theme.FIELD);
			graphics.fillRoundRect(x + 14, top + 5, 13, 13, 4, 4);
			graphics.setColor(on ? Theme.ACCENT : Theme.FIELD_LINE);
			graphics.drawRoundRect(x + 14, top + 5, 13, 13, 4, 4);
			if (on)
			{
				graphics.setColor(Theme.ON_ACCENT);
				graphics.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				graphics.drawPolyline(new int[]{x + 17, x + 20, x + 25}, new int[]{top + 12, top + 15, top + 8}, 3);
				graphics.setStroke(new BasicStroke(1));
			}
			graphics.setColor(on ? Theme.TEXT : Theme.MUTED);
			graphics.drawString(NodeLabels.setting(type, key), x + 34, top + 16);
			return;
		}
		if (isFreeText(key))
		{
			graphics.setColor(Theme.FIELD);
			graphics.fillRoundRect(x + 14, top + 2, WIDTH - 28, 20, 8, 8);
			graphics.setColor(Theme.FIELD_LINE);
			graphics.drawRoundRect(x + 14, top + 2, WIDTH - 28, 20, 8, 8);
			graphics.setFont(Theme.mono(12));
			graphics.setColor(Theme.TEXT);
			graphics.drawString(fit(text, graphics.getFontMetrics(), WIDTH - 40), x + 20, top + 16);
			return;
		}
		String label = NodeLabels.setting(type, key);
		graphics.setColor(Theme.MUTED);
		graphics.drawString(label, x + 14, top + 16);
		int space = WIDTH - 28 - metrics.stringWidth(label) - 8;
		Color swatch = colour(text);
		graphics.setFont(Theme.mono(12));
		FontMetrics mono = graphics.getFontMetrics();
		String shown = fit(text, mono, space - (swatch != null ? 20 : 0));
		int right = x + WIDTH - 14;
		graphics.setColor(Theme.TEXT);
		graphics.drawString(shown, right - mono.stringWidth(shown), top + 16);
		if (swatch != null)
		{
			graphics.setColor(swatch);
			graphics.fillRoundRect(right - mono.stringWidth(shown) - 20, top + 5, 14, 14, 6, 6);
		}
	}

	private static boolean isFreeText(String key)
	{
		return "pattern".equals(key) || "template".equals(key) || "text".equals(key) || "message".equals(key);
	}

	static Color colour(String text)
	{
		if (text == null || !text.matches("#[0-9a-fA-F]{6}"))
		{
			return null;
		}
		return new Color(Integer.parseInt(text.substring(1), 16));
	}

	private static String fit(String text, FontMetrics metrics, int width)
	{
		if (metrics.stringWidth(text) <= width)
		{
			return text;
		}
		String cut = text;
		while (!cut.isEmpty() && metrics.stringWidth(cut + "\u2026") > width)
		{
			cut = cut.substring(0, cut.length() - 1);
		}
		return cut + "\u2026";
	}

	private GraphNode nodeAt(Point point)
	{
		List<GraphNode> nodes = graph.nodes();
		for (int i = nodes.size() - 1; i >= 0; i--)
		{
			GraphNode node = nodes.get(i);
			if (bounds(node).contains(point))
			{
				return node;
			}
		}
		return null;
	}

	private GraphNode outputAt(Point point)
	{
		for (GraphNode node : graph.nodes())
		{
			if (NodeCatalog.outputType(node.getType()) != null && outputPort(node).distance(point) <= PORT + 4)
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
			for (String port : graph.inputs(node.getId()).keySet())
			{
				if (inputPort(node, index++).distance(point) <= PORT + 6)
				{
					return new String[]{node.getId(), port};
				}
			}
		}
		return null;
	}

	private String[] fittingInputAt(Point point)
	{
		String[] input = inputAt(point);
		GraphNode source = find(wireFrom);
		GraphNode target = input == null ? null : find(input[0]);
		if (source == null || target == null || target.getId().equals(source.getId())
			|| !fits(NodeCatalog.outputType(source.getType()), graph.inputs(target.getId()).get(input[1]))
			|| !graph.canConnect(source.getId(), target.getId(), input[1]))
		{
			return null;
		}
		return input;
	}

	private JPopupMenu addMenu(Point at)
	{
		JPopupMenu menu = new JPopupMenu();
		menu.add(heading("ADD A NODE"));
		for (Map.Entry<String, List<String>> group : NodeLabels.palette(NodeCatalog.types(), "").entrySet())
		{
			JMenu sub = new JMenu(group.getKey());
			for (String type : group.getValue())
			{
				JMenuItem item = new JMenuItem(NodeLabels.name(type));
				item.addActionListener(e -> add(type, at));
				sub.add(item);
			}
			menu.add(sub);
		}
		return menu;
	}

	private JPopupMenu nodeMenu(GraphNode node)
	{
		Set<String> ids = selection.ids();
		String count = ids.size() > 1 ? ids.size() + " nodes" : null;
		JPopupMenu menu = new JPopupMenu();
		menu.add(heading(count != null ? count.toUpperCase(Locale.ROOT) : NodeLabels.name(node.getType()).toUpperCase(Locale.ROOT)));
		JMenuItem duplicate = new JMenuItem(count != null ? "Duplicate " + count : "Duplicate");
		duplicate.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
		duplicate.addActionListener(e -> duplicateSelection());
		menu.add(duplicate);
		boolean wired = graph.wires().stream().anyMatch(wire -> ids.contains(wire.getFromNode()) || ids.contains(wire.getToNode()));
		JMenuItem disconnect = new JMenuItem(wired ? "Disconnect all" : "Disconnect all (no wires)");
		disconnect.setEnabled(wired);
		disconnect.addActionListener(e -> disconnectAll(ids));
		menu.add(disconnect);
		if (templateActions != null)
		{
			menu.addSeparator();
			JMenuItem save = new JMenuItem("Save as template\u2026");
			save.setEnabled(ids.size() > 1);
			save.setToolTipText(ids.size() > 1 ? null : "Select 2 or more nodes to save them as a template");
			save.addActionListener(e -> templateActions.saveAsTemplate(ids));
			menu.add(save);
			if (node.getInstance() != null)
			{
				JMenuItem select = new JMenuItem("Select the instance");
				select.addActionListener(e -> select(membersOf(node.getInstance())));
				menu.add(select);
				JMenuItem decouple = new JMenuItem("Decouple instance\u2026");
				decouple.addActionListener(e -> templateActions.decouple(node.getInstance()));
				menu.add(decouple);
			}
		}
		menu.addSeparator();
		JMenuItem delete = new JMenuItem(count != null ? "Delete " + count : "Delete node");
		delete.setForeground(Theme.DANGER);
		delete.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
		delete.addActionListener(e -> deleteSelection());
		menu.add(delete);
		return menu;
	}

	private static JLabel heading(String text)
	{
		JLabel label = Theme.label(text, Theme.FAINT, Font.BOLD, 11);
		label.setBorder(new EmptyBorder(4, 10, 6, 10));
		return label;
	}

	private class Drop extends TransferHandler
	{
		@Override
		public boolean canImport(TransferSupport support)
		{
			return support.isDataFlavorSupported(DataFlavor.stringFlavor);
		}

		@Override
		public boolean importData(TransferSupport support)
		{
			try
			{
				String type = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
				if (!NodeCatalog.types().contains(type))
				{
					return false;
				}
				Point at = support.isDrop() ? model(support.getDropLocation().getDropPoint()) : visibleOrigin();
				add(type, new Point(at.x - WIDTH / 2, at.y - HEADER / 2));
				requestFocusInWindow();
				return true;
			}
			catch (UnsupportedFlavorException | IOException e)
			{
				return false;
			}
		}
	}

	private class Mouse extends MouseAdapter
	{
		@Override
		public void mouseMoved(MouseEvent e)
		{
			hoverAt(model(e.getPoint()));
		}

		@Override
		public void mouseExited(MouseEvent e)
		{
			if (hover != null)
			{
				hover = null;
				repaint();
			}
		}

		@Override
		public void mousePressed(MouseEvent e)
		{
			hint.accept(null);
			keyFocus = false;
			requestFocusInWindow();
			Point point = model(e.getPoint());
			if (e.isPopupTrigger())
			{
				popup(e);
				return;
			}
			if (space && SwingUtilities.isLeftMouseButton(e))
			{
				startPan(e);
				return;
			}
			if (!SwingUtilities.isLeftMouseButton(e))
			{
				return;
			}
			String tab = InstanceFrames.tabAt(frames(), point);
			if (tab != null)
			{
				select(membersOf(tab));
				pressedNode = null;
				dragStart = point;
				dragApplied = new Point();
				moved = false;
				return;
			}
			Wire cut = handleAt(point);
			if (cut != null)
			{
				hover = null;
				disconnect(cut.getToNode(), cut.getToPort());
				return;
			}
			GraphNode output = outputAt(point);
			if (output != null)
			{
				startWire(output.getId(), point);
				return;
			}
			String[] input = inputAt(point);
			if (input != null)
			{
				for (Wire wire : graph.wires())
				{
					if (wire.getToNode().equals(input[0]) && wire.getToPort().equals(input[1]))
					{
						if (!graph.disconnect(input[0], input[1]))
						{
							hint.accept(LOCKED_HINT);
							return;
						}
						startWire(wire.getFromNode(), point);
						changed.run();
						return;
					}
				}
			}
			GraphNode node = nodeAt(point);
			if (node == null)
			{
				boxStart = point;
				boxEnd = null;
				boxShift = e.isShiftDown();
				boxPreview = null;
				return;
			}
			selection.press(node.getId(), e.isShiftDown());
			selectionChanged();
			if (selection.ids().contains(node.getId()))
			{
				pressedNode = e.isShiftDown() ? null : node.getId();
				dragStart = point;
				dragApplied = new Point();
				moved = false;
			}
		}

		private void startPan(MouseEvent e)
		{
			JViewport viewport = viewport();
			if (viewport == null)
			{
				return;
			}
			panFrom = e.getLocationOnScreen();
			panView = viewport.getViewPosition();
			setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		}

		private void startWire(String from, Point point)
		{
			wireFrom = from;
			wireEnd = point;
			wireTarget = null;
			GraphNode source = find(from);
			String type = NodeCatalog.outputType(source.getType());
			hint.accept("Connecting from " + NodeLabels.name(source.getType()) + " \u00b7 " + NodeLabels.output(source.getType())
				+ ". Release on a " + ("boolean".equals(type) ? "yes / no" : type) + " input, or press Esc to cancel.");
		}

		@Override
		public void mouseDragged(MouseEvent e)
		{
			JViewport viewport = viewport();
			if (panFrom != null && viewport != null)
			{
				viewport.setViewPosition(PanZoom.pan(panView, panFrom, e.getLocationOnScreen(), getSize(), viewport.getExtentSize()));
				return;
			}
			Point point = model(e.getPoint());
			if (wireFrom != null)
			{
				wireEnd = point;
				wireTarget = fittingInputAt(point);
				repaint();
			}
			else if (boxStart != null)
			{
				boxEnd = point;
				boxPreview = selection.withBox(SelectionBox.nodesIn(nodeBounds(), SelectionBox.of(boxStart, point)), boxShift);
				repaint();
			}
			else if (dragStart != null)
			{
				Point step = graph.moveAll(selection.ids(), point.x - dragStart.x - dragApplied.x, point.y - dragStart.y - dragApplied.y);
				dragApplied.translate(step.x, step.y);
				moved = true;
				revalidate();
				repaint();
			}
		}

		@Override
		public void mouseReleased(MouseEvent e)
		{
			if (panFrom != null)
			{
				panFrom = null;
				panView = null;
				setSpace(space);
				return;
			}
			if (e.isPopupTrigger())
			{
				popup(e);
				return;
			}
			if (wireFrom != null)
			{
				String[] input = fittingInputAt(model(e.getPoint()));
				if (input != null)
				{
					graph.connect(wireFrom, input[0], input[1]);
				}
				wireFrom = null;
				wireTarget = null;
				hint.accept(null);
				changed.run();
			}
			else if (boxStart != null)
			{
				if (boxPreview == null)
				{
					selection.press(null, boxShift);
				}
				else
				{
					selection.replace(boxPreview);
				}
				boxStart = null;
				boxEnd = null;
				boxPreview = null;
				selectionChanged();
			}
			else if (dragStart != null)
			{
				if (!moved && pressedNode != null)
				{
					select(pressedNode);
				}
				changed.run();
			}
			dragStart = null;
			pressedNode = null;
			repaint();
		}

		private void popup(MouseEvent e)
		{
			GraphNode node = nodeAt(model(e.getPoint()));
			if (node == null)
			{
				addMenu(model(e.getPoint())).show(GraphCanvas.this, e.getX(), e.getY());
				return;
			}
			if (!selection.ids().contains(node.getId()))
			{
				select(node.getId());
			}
			nodeMenu(node).show(GraphCanvas.this, e.getX(), e.getY());
		}
	}
}
