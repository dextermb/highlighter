package com.dextermb.highlighter.tracker;

import com.dextermb.highlighter.filter.BarrowsCheck;
import com.dextermb.highlighter.filter.BarrowsPiece;
import com.dextermb.highlighter.filter.ChargeMessage;
import com.dextermb.highlighter.filter.ChargedItem;
import java.util.Collection;
import com.dextermb.highlighter.filter.Wear;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Objects;
import java.util.Map;

public class WearState
{
	private final Map<BarrowsPiece, Integer> points = new EnumMap<>(BarrowsPiece.class);
	private final Map<ChargedItem, Integer> counts = new EnumMap<>(ChargedItem.class);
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

	public void read(ChargeMessage message)
	{
		counts.put(message.getItem(), message.getCharges());
	}

	public boolean used(ChargedItem item)
	{
		Integer left = counts.get(item);
		if (left == null || left <= 0)
		{
			return false;
		}
		counts.put(item, left - 1);
		return true;
	}

	public Integer counted(int id)
	{
		ChargedItem item = ChargedItem.of(id);
		return item == null ? null : counts.get(item);
	}

	public void loadedCharges(String account, Map<String, Integer> saved)
	{
		if (!Objects.equals(account, this.account))
		{
			return;
		}
		saved.forEach((name, left) ->
		{
			for (ChargedItem item : ChargedItem.values())
			{
				if (item.name().equals(name) && left != null)
				{
					counts.putIfAbsent(item, Math.max(0, left));
				}
			}
		});
	}

	public boolean lose(Collection<BarrowsPiece> worn)
	{
		boolean changed = false;
		for (BarrowsPiece piece : worn)
		{
			Integer left = points.get(piece);
			if (left != null && left > 0)
			{
				points.put(piece, left - 1);
				changed = true;
			}
		}
		return changed;
	}

	public void degraded(BarrowsPiece piece)
	{
		points.put(piece, Wear.QUARTER);
	}

	public SavedWear accountChanged(String account)
	{
		SavedWear save = persisted();
		points.clear();
		counts.clear();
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
		Map<String, Integer> charges = new HashMap<>();
		counts.forEach((item, left) -> charges.put(item.name(), left));
		return new SavedWear(account, copy, charges);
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
