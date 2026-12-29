package com.dextermb.highlighter.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.util.Collections;
import java.util.Locale;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
import net.runelite.client.ui.ColorScheme;

public final class Theme
{
	public static final Color ACCENT = ColorScheme.BRAND_ORANGE;
	public static final Color ACCENT_BACKGROUND = new Color(0x3a2c14);
	public static final Color ON_ACCENT = new Color(0x1a1a1a);
	public static final Color WINDOW = ColorScheme.DARKER_GRAY_COLOR;
	public static final Color SIDEBAR = ColorScheme.DARK_GRAY_COLOR;
	public static final Color BAR = new Color(0x141414);
	public static final Color PANEL = new Color(0x232323);
	public static final Color FIELD = new Color(0x1a1a1a);
	public static final Color LINE = new Color(0x3a3a3a);
	public static final Color DIVIDER = new Color(0x2c2c2c);
	public static final Color NODE = new Color(0x2b2b2b);
	public static final Color NODE_HEADER = new Color(0x333333);
	public static final Color DOT = new Color(0x2e2e2e);
	public static final Color MENU_LINE = new Color(0x4a4a4a);
	public static final Color TEXT = new Color(0xe6e6e6);
	public static final Color BODY = new Color(0xd4d4d4);
	public static final Color MUTED = new Color(0xa5a5a5);
	public static final Color FAINT = new Color(0x8f8f8f);
	public static final Color HANDLE = new Color(0x6e6e6e);
	public static final Color FIELD_LINE = new Color(0x6e6e6e);
	public static final Color WARNING = new Color(0xe0b341);
	public static final Color IDLE_BORDER = new Color(0xb07a2a);
	public static final Color DANGER = new Color(0xff7a7a);
	public static final Color DANGER_BORDER = new Color(0x7a3030);
	public static final Color DANGER_MUTED = new Color(0xc98a8a);
	public static final Color DANGER_BACKGROUND = new Color(0x4a2424);
	public static final Color GOOD = new Color(0x6cc070);
	public static final Color TEXT_TYPE = new Color(0x3fb7a5);
	public static final Color NUMBER_TYPE = new Color(0x5b9cf0);
	public static final Color BOOLEAN_TYPE = new Color(0xc6c6c6);
	public static final Color ANY_TYPE = new Color(0x8f8f8f);

	private Theme()
	{
	}

	public static Color type(String type)
	{
		if ("text".equals(type))
		{
			return TEXT_TYPE;
		}
		if ("number".equals(type))
		{
			return NUMBER_TYPE;
		}
		if ("boolean".equals(type))
		{
			return BOOLEAN_TYPE;
		}
		return ANY_TYPE;
	}

	public static Font font(int style, float size)
	{
		Font base = UIManager.getFont("Label.font");
		return (base == null ? new Font(Font.SANS_SERIF, Font.PLAIN, 12) : base).deriveFont(style, size);
	}

	public static Font mono(float size)
	{
		return new Font(Font.MONOSPACED, Font.PLAIN, Math.round(size));
	}

	public static JLabel label(String text, Color colour, int style, float size)
	{
		JLabel label = new JLabel(text);
		label.setForeground(colour);
		label.setFont(font(style, size));
		return label;
	}

	public static JLabel wrapped(String text, Color colour, int style, float size, int width)
	{
		JLabel label = label("", colour, style, size);
		wrap(label, text, width);
		return label;
	}

	public static void wrap(JLabel label, String text, int width)
	{
		label.setText("<html>" + text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>") + "</html>");
		View view = (View) label.getClientProperty(BasicHTML.propertyKey);
		int height = label.getPreferredSize().height;
		if (view != null)
		{
			view.setSize(width, 0);
			height = (int) Math.ceil(view.getPreferredSpan(View.Y_AXIS));
		}
		Dimension size = new Dimension(width, height);
		label.setPreferredSize(size);
		label.setMinimumSize(size);
		label.setMaximumSize(size);
	}

	public static Border box(Color line, int top, int left, int bottom, int right)
	{
		return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(line),
			BorderFactory.createEmptyBorder(top, left, bottom, right));
	}

	public static JButton button(String text, Color background, Color foreground, Color line)
	{
		JButton button = new FilledButton(text);
		button.setBackground(background);
		button.setForeground(foreground);
		button.setBorder(box(line, 4, 10, 4, 10));
		return button;
	}

	static void fill(AbstractButton button, Graphics g)
	{
		Color colour = button.getBackground();
		if (colour == null)
		{
			return;
		}
		ButtonModel model = button.getModel();
		if (!button.isEnabled())
		{
			colour = PANEL;
		}
		else if (model.isPressed() && model.isArmed())
		{
			colour = mix(colour, Color.BLACK, 0.15f);
		}
		else if (model.isRollover())
		{
			colour = mix(colour, Color.WHITE, 0.08f);
		}
		g.setColor(colour);
		g.fillRect(0, 0, button.getWidth(), button.getHeight());
	}

	public static JLabel overline(String text, Color colour)
	{
		JLabel label = label(text.toUpperCase(Locale.ROOT), colour, Font.BOLD, 11);
		label.setFont(label.getFont().deriveFont(Collections.singletonMap(TextAttribute.TRACKING, 0.05f)));
		return label;
	}

	public static JLabel keyCap(String text)
	{
		JLabel label = label(text, MUTED, Font.PLAIN, 11);
		label.setBorder(box(FIELD_LINE, 1, 5, 1, 5));
		return label;
	}

	public static void focusRing(Component component, Graphics g)
	{
		if (!component.hasFocus())
		{
			return;
		}
		Graphics2D graphics = (Graphics2D) g.create();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		boolean onAccent = ACCENT.equals(component.getBackground());
		graphics.setColor(onAccent ? ON_ACCENT : ACCENT);
		graphics.setStroke(new BasicStroke(2));
		int inset = onAccent ? 3 : 1;
		graphics.drawRect(inset, inset, component.getWidth() - inset * 2 - 1, component.getHeight() - inset * 2 - 1);
		graphics.dispose();
	}

	private static Color mix(Color from, Color to, float amount)
	{
		return new Color(
			Math.round(from.getRed() + (to.getRed() - from.getRed()) * amount),
			Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
			Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * amount));
	}

	public static JTextField field(String text, boolean mono)
	{
		JTextField field = new JTextField(text);
		field.setBackground(FIELD);
		field.setForeground(TEXT);
		field.setCaretColor(TEXT);
		field.setBorder(mono ? box(FIELD_LINE, 4, 8, 4, 8) : box(FIELD_LINE, 5, 8, 3, 8));
		field.setFont(mono ? mono(13) : font(Font.PLAIN, 13));
		return field;
	}

	public static <T extends JComponent> T left(T component)
	{
		component.setAlignmentX(Component.LEFT_ALIGNMENT);
		return component;
	}
}
