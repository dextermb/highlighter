package com.dextermb.highlighter;

import com.dextermb.highlighter.filter.Place;
import net.runelite.api.gameval.InterfaceID;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PlacesTest
{
	@Test
	public void anItemInTheBankOrTheSharedBankIsInTheBank()
	{
		assertEquals(Place.BANK, Places.of(InterfaceID.Bankmain.ITEMS));
		assertEquals(Place.BANK, Places.of(InterfaceID.SharedBank.ITEMS));
	}

	@Test
	public void anItemInTheEquipmentIsEquipped()
	{
		assertEquals(Place.EQUIPMENT, Places.of(InterfaceID.Wornitems.SLOT0));
	}

	@Test
	public void anItemInTheInventoryOrASidePanelIsInTheInventory()
	{
		assertEquals(Place.INVENTORY, Places.of(InterfaceID.Inventory.ITEMS));
		assertEquals(Place.INVENTORY, Places.of(InterfaceID.Bankside.ITEMS));
	}
}
