package com.dextermb.highlighter.editor;

import com.dextermb.highlighter.ui.Theme;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class ColourField extends JPanel
{
	private static final int WHEEL = 168;
	private static final int IMAGE_SCALE = 2;
	private static final int MARKER = 12;
	private static final int SWATCH = 16;
	private static BufferedImage wheelImage;

	private final Consumer<String> apply;
	private final JTextField input = new JTextField();
	private final JButton swatch = new JButton();
	private final JPanel box = new JPanel(new BorderLayout(8, 0));
	private final JPopupMenu popup = new JPopupMenu();
	private final Wheel wheel = new Wheel();
	private final JSlider brightnessSlider = new JSlider(0, 100, 100);
	private final JLabel brightnessShown = Theme.label("100%", Theme.BODY, Font.PLAIN, 12);
	private float hue;
	private float saturation;
	private float brightness;
	private String applied;
	private boolean syncing;

	ColourField(String name, Color chosen, Consumer<String> apply)
	{
		super(new BorderLayout());
		this.apply = apply;
		this.applied = ColourText.of(chosen);
		setOpaque(false);

		input.setText(applied);
		input.setBorder(BorderFactory.createEmptyBorder());
		input.setOpaque(false);
		input.setForeground(Theme.TEXT);
		input.setCaretColor(Theme.TEXT);
		input.setFont(Theme.mono(13));
		input.getAccessibleContext().setAccessibleName(name);

		swatch.setIcon(swatchIcon());
		swatch.setContentAreaFilled(false);
		swatch.setBorder(BorderFactory.createEmptyBorder());
		swatch.setFocusable(false);
		swatch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		swatch.setToolTipText("Choose a colour");
		swatch.getAccessibleContext().setAccessibleName("Choose " + name.toLowerCase());
		swatch.addActionListener(e -> open());

		box.setBackground(Theme.FIELD);
		box.setBorder(Theme.box(Theme.FIELD_LINE, 4, 8, 4, 8));
		box.add(swatch, BorderLayout.WEST);
		box.add(input, BorderLayout.CENTER);
		add(box, BorderLayout.CENTER);
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

		takeColour(chosen);
		buildPopup();
		listen();
	}

	private void buildPopup()
	{
		JPanel wheelRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		wheelRow.setOpaque(false);
		wheelRow.add(wheel);

		brightnessSlider.setOpaque(false);
		brightnessSlider.setFocusable(false);
		brightnessSlider.getAccessibleContext().setAccessibleName("Brightness");
		brightnessSlider.addChangeListener(e ->
		{
			brightnessShown.setText(brightnessSlider.getValue() + "%");
			if (!syncing)
			{
				brightness = brightnessSlider.getValue() / 100f;
				picked();
			}
		});
		brightnessShown.setPreferredSize(new Dimension(40, 20));
		brightnessShown.setHorizontalAlignment(JLabel.RIGHT);
		JPanel sliderRow = new JPanel(new BorderLayout(8, 0));
		sliderRow.setOpaque(false);
		sliderRow.add(Theme.label("Brightness", Theme.MUTED, Font.PLAIN, 12), BorderLayout.WEST);
		sliderRow.add(brightnessSlider, BorderLayout.CENTER);
		sliderRow.add(brightnessShown, BorderLayout.EAST);

		JPanel content = new JPanel(new BorderLayout(0, 10));
		content.setBackground(Theme.FIELD);
		content.setBorder(BorderFactory.createEmptyBorder(12, 10, 8, 10));
		content.add(wheelRow, BorderLayout.CENTER);
		content.add(sliderRow, BorderLayout.SOUTH);
		popup.setFocusable(false);
		popup.setBorder(BorderFactory.createLineBorder(Theme.MENU_LINE));
		popup.setBackground(Theme.FIELD);
		popup.add(content);
	}

	private void listen()
	{
		input.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				typed();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				typed();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
				typed();
			}
		});
		input.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusGained(FocusEvent e)
			{
				box.setBorder(Theme.box(Theme.ACCENT, 4, 8, 4, 8));
				input.selectAll();
				showPopup();
			}

			@Override
			public void focusLost(FocusEvent e)
			{
				box.setBorder(Theme.box(Theme.FIELD_LINE, 4, 8, 4, 8));
				popup.setVisible(false);
				write(input.getText());
			}
		});
		input.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (input.isFocusOwner() && !popup.isVisible())
				{
					showPopup();
				}
			}
		});
		input.addActionListener(e ->
		{
			popup.setVisible(false);
			write(input.getText());
		});
		input.addKeyListener(new KeyAdapter()
		{
			@Override
			public void keyPressed(KeyEvent e)
			{
				if (e.getKeyCode() == KeyEvent.VK_ESCAPE && popup.isVisible())
				{
					popup.setVisible(false);
					e.consume();
				}
			}
		});
	}

	@Override
	public void removeNotify()
	{
		popup.setVisible(false);
		super.removeNotify();
	}

	private void open()
	{
		if (input.isFocusOwner())
		{
			showPopup();
		}
		else
		{
			input.requestFocusInWindow();
		}
	}

	private void showPopup()
	{
		if (popup.isVisible())
		{
			return;
		}
		popup.setPreferredSize(null);
		Dimension size = popup.getPreferredSize();
		int width = Math.max(box.getWidth(), size.width);
		popup.setPopupSize(new Dimension(width, size.height));
		popup.show(box, box.getWidth() - width, box.getHeight() + 2);
		input.requestFocusInWindow();
	}

	private void typed()
	{
		if (syncing)
		{
			return;
		}
		Color colour = GraphCanvas.colour(input.getText().trim());
		if (colour != null)
		{
			takeColour(colour);
		}
	}

	private void takeColour(Color colour)
	{
		float[] hsb = Color.RGBtoHSB(colour.getRed(), colour.getGreen(), colour.getBlue(), null);
		hue = hsb[0];
		saturation = hsb[1];
		brightness = hsb[2];
		syncing = true;
		brightnessSlider.setValue(Math.round(brightness * 100));
		syncing = false;
		swatch.repaint();
		wheel.repaint();
	}

	private void picked()
	{
		String text = ColourText.of(colour());
		syncing = true;
		input.setText(text);
		syncing = false;
		swatch.repaint();
		wheel.repaint();
		write(text);
	}

	private void write(String text)
	{
		if (!text.equals(applied))
		{
			applied = text;
			apply.accept(text);
		}
	}

	private Color colour()
	{
		return Color.getHSBColor(hue, saturation, brightness);
	}

	private Icon swatchIcon()
	{
		return new Icon()
		{
			@Override
			public void paintIcon(Component component, Graphics g, int x, int y)
			{
				g.setColor(colour());
				g.fillRoundRect(x, y, SWATCH, SWATCH, 5, 5);
			}

			@Override
			public int getIconWidth()
			{
				return SWATCH;
			}

			@Override
			public int getIconHeight()
			{
				return SWATCH;
			}
		};
	}

	private static BufferedImage wheelImage()
	{
		if (wheelImage == null)
		{
			int size = WHEEL * IMAGE_SCALE;
			double radius = size / 2.0;
			BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < size; y++)
			{
				for (int x = 0; x < size; x++)
				{
					double dx = x + 0.5 - radius;
					double dy = y + 0.5 - radius;
					double edge = radius - Math.hypot(dx, dy);
					if (edge <= -1)
					{
						continue;
					}
					float[] hs = ColourWheel.hueAndSaturation(dx, dy, radius);
					int alpha = (int) Math.round(255 * Math.max(0, Math.min(1, edge + 0.5)));
					int rgb = Color.HSBtoRGB(hs[0], hs[1], 1) & 0xFFFFFF;
					image.setRGB(x, y, alpha << 24 | rgb);
				}
			}
			wheelImage = image;
		}
		return wheelImage;
	}

	private final class Wheel extends JPanel
	{
		Wheel()
		{
			setOpaque(false);
			setPreferredSize(new Dimension(WHEEL, WHEEL));
			setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
			getAccessibleContext().setAccessibleName("Colour wheel");
			MouseAdapter mouse = new MouseAdapter()
			{
				@Override
				public void mousePressed(MouseEvent e)
				{
					pick(e);
				}

				@Override
				public void mouseDragged(MouseEvent e)
				{
					pick(e);
				}
			};
			addMouseListener(mouse);
			addMouseMotionListener(mouse);
		}

		private void pick(MouseEvent e)
		{
			double radius = WHEEL / 2.0;
			float[] hs = ColourWheel.hueAndSaturation(e.getX() - radius, e.getY() - radius, radius);
			hue = hs[0];
			saturation = hs[1];
			picked();
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D graphics = (Graphics2D) g.create();
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			graphics.drawImage(wheelImage(), 0, 0, WHEEL, WHEEL, null);
			graphics.setColor(new Color(0, 0, 0, Math.round(255 * (1 - brightness))));
			graphics.fill(new Ellipse2D.Double(0, 0, WHEEL, WHEEL));

			double radius = WHEEL / 2.0;
			Point2D at = ColourWheel.point(hue, saturation, radius);
			Ellipse2D marker = new Ellipse2D.Double(radius + at.getX() - MARKER / 2.0, radius + at.getY() - MARKER / 2.0, MARKER, MARKER);
			graphics.setColor(colour());
			graphics.fill(marker);
			graphics.setStroke(new BasicStroke(3f));
			graphics.setColor(new Color(0, 0, 0, 140));
			graphics.draw(marker);
			graphics.setStroke(new BasicStroke(1.5f));
			graphics.setColor(Color.WHITE);
			graphics.draw(marker);
			graphics.dispose();
		}
	}
}
