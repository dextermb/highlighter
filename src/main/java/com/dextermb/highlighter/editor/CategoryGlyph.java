package com.dextermb.highlighter.editor;

import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

enum CategoryGlyph
{
	PLACE, ITEM, LOOKUP, NPC, CONSTANT, COMPARE, LOGIC, TEXT, MATH, STATE, STYLE, INVENTORY, NPC_STYLE;

	static CategoryGlyph of(String heading)
	{
		switch (heading)
		{
			case "Place":
				return PLACE;
			case "Item":
				return ITEM;
			case "Item lookup":
				return LOOKUP;
			case "NPC":
				return NPC;
			case "Compare":
				return COMPARE;
			case "Logic":
				return LOGIC;
			case "Text":
				return TEXT;
			case "Math":
				return MATH;
			case "State":
				return STATE;
			case "Style and menu":
				return STYLE;
			case "Inventory":
				return INVENTORY;
			case "NPC style":
				return NPC_STYLE;
			default:
				return CONSTANT;
		}
	}

	static CategoryGlyph ofType(String type)
	{
		return of(NodeLabels.heading(type));
	}

	Shape shape()
	{
		Path2D path = new Path2D.Double();
		switch (this)
		{
			case PLACE:
				path.moveTo(12, 21);
				path.curveTo(8, 16.5, 6, 13, 6, 10);
				path.append(new Arc2D.Double(6, 4, 12, 12, 180, -180, Arc2D.OPEN), true);
				path.curveTo(18, 13, 16, 16.5, 12, 21);
				path.closePath();
				path.append(new Line2D.Double(12, 8, 12, 12), false);
				break;
			case ITEM:
				path.moveTo(4, 8);
				path.lineTo(12, 4);
				path.lineTo(20, 8);
				path.lineTo(20, 16);
				path.lineTo(12, 20);
				path.lineTo(4, 16);
				path.closePath();
				path.moveTo(4, 8);
				path.lineTo(12, 12);
				path.lineTo(20, 8);
				path.append(new Line2D.Double(12, 12, 12, 20), false);
				break;
			case LOOKUP:
				path.append(new Ellipse2D.Double(4, 4, 14, 14), false);
				path.append(new Line2D.Double(20, 20, 16, 16), false);
				break;
			case CONSTANT:
				path.append(new Line2D.Double(10, 4, 8, 20), false);
				path.append(new Line2D.Double(16, 4, 14, 20), false);
				path.append(new Line2D.Double(5, 9, 20, 9), false);
				path.append(new Line2D.Double(4, 15, 19, 15), false);
				break;
			case COMPARE:
				path.moveTo(6, 5);
				path.lineTo(18, 10);
				path.lineTo(6, 15);
				path.append(new Line2D.Double(6, 20, 18, 20), false);
				break;
			case LOGIC:
				path.append(new Ellipse2D.Double(3, 6, 12, 12), false);
				path.append(new Ellipse2D.Double(9, 6, 12, 12), false);
				break;
			case TEXT:
				path.moveTo(5, 7);
				path.lineTo(5, 4);
				path.lineTo(19, 4);
				path.lineTo(19, 7);
				path.append(new Line2D.Double(12, 4, 12, 20), false);
				path.append(new Line2D.Double(9, 20, 15, 20), false);
				break;
			case MATH:
				path.append(new Line2D.Double(12, 4, 12, 14), false);
				path.append(new Line2D.Double(7, 9, 17, 9), false);
				path.append(new Line2D.Double(7, 19, 17, 19), false);
				break;
			case STATE:
				path.append(new Arc2D.Double(4, 4, 16, 16, 0, -315, Arc2D.OPEN), false);
				path.moveTo(20, 4);
				path.lineTo(20, 9);
				path.lineTo(15, 9);
				break;
			case STYLE:
				path.moveTo(12, 3);
				path.curveTo(8, 8, 6, 11, 6, 14);
				path.append(new Arc2D.Double(6, 8, 12, 12, 180, 180, Arc2D.OPEN), true);
				path.curveTo(18, 11, 16, 8, 12, 3);
				path.closePath();
				break;
			case INVENTORY:
				path.moveTo(5, 8);
				path.lineTo(19, 8);
				path.lineTo(18, 20);
				path.lineTo(6, 20);
				path.closePath();
				path.moveTo(9, 8);
				path.lineTo(9, 6);
				path.append(new Arc2D.Double(9, 3, 6, 6, 180, -180, Arc2D.OPEN), true);
				path.lineTo(15, 8);
				break;
			case NPC:
				path.append(new Ellipse2D.Double(8, 4, 8, 8), false);
				path.moveTo(4, 20);
				path.curveTo(5, 16, 8, 14, 12, 14);
				path.curveTo(16, 14, 19, 16, 20, 20);
				break;
			default:
				path.append(new Ellipse2D.Double(6.5, 5, 7, 7), false);
				path.moveTo(3, 20);
				path.curveTo(4, 16.5, 6.5, 15, 10, 15);
				path.moveTo(18, 12);
				path.curveTo(16, 14.5, 15, 16, 15, 17.5);
				path.append(new Arc2D.Double(15, 14.5, 6, 6, 180, 180, Arc2D.OPEN), true);
				path.curveTo(21, 16, 20, 14.5, 18, 12);
				path.closePath();
				break;
		}
		return path;
	}
}
