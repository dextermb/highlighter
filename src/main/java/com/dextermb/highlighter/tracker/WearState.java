package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.BarrowsCheck;
import com.dextermb.highlighter.filter.BarrowsPiece;
import com.dextermb.highlighter.filter.CombatClock.Phase;
import java.util.Collection;
import com.dextermb.highlighter.filter.Wear;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Objects;
import java.util.Map;

public class WearState
{
	private static final int TICKS_PER_POINT = 90;

	private final Map<BarrowsPiece, Integer> points = new EnumMap<>(BarrowsPiece.class);
	private final Map<BarrowsPiece, Integer> combatTicks = new EnumMap<>(BarrowsPiece.class);
	private String account;

	public void checked(BarrowsCheck check)
	{
		points.put(check.getPiece(), check.getPoints());
	}

	public Integer charges(int id)
	{
		BarrowsPiece piece = BarrowsPiece.of(id);
		Integer left = piece == null ? null : points.get(piece);
		return left == null ? null : Wear.charges(id, left);
	}

	public boolean tick(Phase phase, Collection<BarrowsPiece> worn)
	{
		if (phase == Phase.OUT)
		{
			return false;
		}
		boolean changed = false;
		for (BarrowsPiece piece : worn)
		{
			int lost = phase == Phase.STARTED ? 1 : 0;
			int ticks = combatTicks.getOrDefault(piece, 0) + 1;
			if (ticks == TICKS_PER_POINT)
			{
				lost++;
				ticks = 0;
			}
			combatTicks.put(piece, ticks);
			Integer left = points.get(piece);
			if (left != null && lost > 0 && left > 0)
			{
				points.put(piece, Math.max(0, left - lost));
				changed = true;
			}
		}
		return changed;
	}

	public void degraded(BarrowsPiece piece)
	{
		points.put(piece, Wear.QUARTER);
		combatTicks.remove(piece);
	}

	public SavedWear accountChanged(String account)
	{
		SavedWear save = persisted();
		points.clear();
		combatTicks.clear();
		this.account = account;
		return save;
	}

	public SavedWear persisted()
	{
		if (account == null)
		{
			return null;
		}
		Map<String, Integer> copy = new HashMap<>();
		points.forEach((piece, left) -> copy.put(piece.name(), left));
		return new SavedWear(account, copy);
	}

	public void loaded(String account, Map<String, Integer> saved)
	{
		if (!Objects.equals(account, this.account))
		{
			return;
		}
		saved.forEach((name, left) ->
		{
			for (BarrowsPiece piece : BarrowsPiece.values())
			{
				if (piece.name().equals(name) && left != null)
				{
					points.putIfAbsent(piece, Math.max(0, Math.min(Wear.QUARTER, left)));
				}
			}
		});
	}
}
