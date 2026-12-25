package com.dextermb.highlighter.filter;

public final class Wear
{
	private Wear()
	{
	}

	public static final int QUARTER = 250;

	public static Integer charges(int id, int points)
	{
		BarrowsPiece piece = BarrowsPiece.of(id);
		int tier = piece == null ? 0 : piece.tier(id);
		if (tier == 0)
		{
			return null;
		}
		return (tier / 25 - 1) * QUARTER + points;
	}

	public static BarrowsPiece degraded(int oldId, int newId)
	{
		BarrowsPiece piece = BarrowsPiece.of(oldId);
		return piece != null && piece.after(oldId) == newId ? piece : null;
	}
}
