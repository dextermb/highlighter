package com.dextermb.highlighter.filter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;

final class KnownCharges
{
	static final Map<Integer, Integer> COUNTS = new HashMap<>();
	static final Set<Integer> UNLIMITED = new HashSet<>();
	static final List<Integer> ROWS = new ArrayList<>();

	static
	{
		unlimited(ItemID.AMULET_OF_GLORY_INF, "Amulet of eternal glory");
		unlimited(ItemID.ARDY_CAPE_EASY, "Ardougne cloak 1");
		unlimited(ItemID.ARDY_CAPE_ELITE, "Ardougne cloak 4");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_ITHELL, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_IORWERTH, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_TRAHAEARN, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_CADARN, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_CRWYS, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_MEILYR, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_AMLODD, "Bow of Faerdhinen (c)");
		unlimited(ItemID.BOW_OF_FAERDHINEN_INFINITE_DEADMAN, "Bow of Faerdhinen (c)");
		unlimited(ItemID.DESERT_AMULET_ELITE, "Desert amulet 4");
		unlimited(ItemID.MAGIC_STRUNG_LYRE_INFINITE, "Enchanted lyre(i)");
		unlimited(ItemID.PRIF_TELEPORT_CRYSTAL, "Eternal teleport crystal");
		unlimited(ItemID.FREMENNIK_BOOTS_ELITE, "Fremennik sea boots 4");
		unlimited(ItemID.CA_OFFHAND_HARD, "Ghommal's hilt 3");
		unlimited(ItemID.CA_OFFHAND_GRANDMASTER, "Ghommal's hilt 6");
		unlimited(ItemID.SEERS_HEADBAND_ELITE, "Kandarin headgear 4");
		unlimited(ItemID.MORYTANIA_LEGS_ELITE, "Morytania legs 4");
		unlimited(ItemID.ZEAH_BLESSING_ELITE, "Rada's blessing 4");
		unlimited(ItemID.MM2_ROYAL_SEED_POD, "Royal seed pod");
		unlimited(ItemID.SLAYER_RING_ETERNAL, "Slayer ring (eternal)");
		unlimited(ItemID.WESTERN_BANNER_ELITE, "Western banner 4");

		count(ItemID.ARCHIVISTS_FOLIO_EMPTY, 0, "Archivist's folio (inert) (Inert)");
		count(ItemID.ARCLIGHT_INACTIVE, 0, "Arclight (inactive) (Inactive)");
		count(ItemID.TOXIC_BLOWPIPE_ORNAMENT, 0, "Blazing blowpipe (empty) (Empty)");
		count(ItemID.BLOOD_MOON_CHESTPLATE, 3000, "Blood Moon chestplate (New)");
		count(ItemID.BLOOD_MOON_CHESTPLATE_BROKEN, 0, "Blood Moon chestplate (broken) (Broken)");
		count(ItemID.BLOOD_MOON_HELM, 3000, "Blood Moon helm (New)");
		count(ItemID.BLOOD_MOON_HELM_BROKEN, 0, "Blood Moon helm (broken) (Broken)");
		count(ItemID.BLOOD_MOON_TASSETS, 3000, "Blood Moon tassets (New)");
		count(ItemID.BLOOD_MOON_TASSETS_BROKEN, 0, "Blood Moon tassets (broken) (Broken)");
		count(ItemID.FROST_MOON_CHESTPLATE, 3000, "Blue Moon chestplate (New)");
		count(ItemID.FROST_MOON_CHESTPLATE_BROKEN, 0, "Blue Moon chestplate (broken) (Broken)");
		count(ItemID.FROST_MOON_HELM, 3000, "Blue Moon helm (New)");
		count(ItemID.FROST_MOON_HELM_BROKEN, 0, "Blue Moon helm (broken) (Broken)");
		count(ItemID.FROST_MOON_TASSETS, 3000, "Blue Moon tassets (New)");
		count(ItemID.FROST_MOON_TASSETS_BROKEN, 0, "Blue Moon tassets (broken) (Broken)");
		count(ItemID.BOTTOMLESS_COMPOST_BUCKET, 0, "Bottomless compost bucket (Empty)");
		count(ItemID.BOTTOMLESS_MILK_BUCKET, 0, "Bottomless milk bucket (empty) (Empty)");
		count(ItemID.BOW_OF_FAERDHINEN_INACTIVE, 0, "Bow of Faerdhinen (inactive) (Inactive)");
		count(ItemID.CAMPHOR_BLOWPIPE_EMPTY, 0, "Camphor blowpipe (empty) (Empty)");
		count(ItemID.COWBELL_AMULET_EMPTY, 0, "Cowbell amulet (Empty)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_HEFIN, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_ITHELL, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_IORWERTH, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_TRAHAEARN, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_CADARN, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_CRWYS, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_AMLODD, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_CHESTPLATE_INACTIVE_DEADMAN, 0, "Crystal body (inactive) (Inactive)");
		count(ItemID.CRYSTAL_BOW_2500, 2500, "Crystal bow (New)");
		count(ItemID.CRYSTAL_BOW_INACTIVE, 0, "Crystal bow (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HALBERD_2500, 2500, "Crystal halberd (New)");
		count(ItemID.CRYSTAL_HALBERD_INACTIVE, 0, "Crystal halberd (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_HEFIN, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_ITHELL, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_IORWERTH, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_TRAHAEARN, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_CADARN, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_CRWYS, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_AMLODD, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_HELMET_INACTIVE_DEADMAN, 0, "Crystal helm (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_HEFIN, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_ITHELL, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_IORWERTH, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_TRAHAEARN, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_CADARN, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_CRWYS, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_AMLODD, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.CRYSTAL_PLATELEGS_INACTIVE_DEADMAN, 0, "Crystal legs (inactive) (Inactive)");
		count(ItemID.ECLIPSE_MOON_CHESTPLATE, 3000, "Eclipse Moon chestplate (New)");
		count(ItemID.ECLIPSE_MOON_CHESTPLATE_BROKEN, 0, "Eclipse Moon chestplate (broken) (Broken)");
		count(ItemID.ECLIPSE_MOON_HELM, 3000, "Eclipse Moon helm (New)");
		count(ItemID.ECLIPSE_MOON_HELM_BROKEN, 0, "Eclipse Moon helm (broken) (Broken)");
		count(ItemID.ECLIPSE_MOON_TASSETS, 3000, "Eclipse Moon tassets (New)");
		count(ItemID.ECLIPSE_MOON_TASSETS_BROKEN, 0, "Eclipse Moon tassets (broken) (Broken)");
		count(ItemID.ECTOPHIAL_EMPTY, 0, "Ectophial (Empty)");
		count(ItemID.ECTOPHIAL, 1, "Ectophial (Full)");
		count(ItemID.SLAYER_SPRAY_PUMP_0, 0, "Fungicide spray 0 (0)");
		count(ItemID.SLAYER_SPRAY_PUMP_1, 1, "Fungicide spray 1 (1)");
		count(ItemID.SLAYER_SPRAY_PUMP_10, 10, "Fungicide spray 10 (10)");
		count(ItemID.SLAYER_SPRAY_PUMP_2, 2, "Fungicide spray 2 (2)");
		count(ItemID.SLAYER_SPRAY_PUMP_3, 3, "Fungicide spray 3 (3)");
		count(ItemID.SLAYER_SPRAY_PUMP_4, 4, "Fungicide spray 4 (4)");
		count(ItemID.SLAYER_SPRAY_PUMP_5, 5, "Fungicide spray 5 (5)");
		count(ItemID.SLAYER_SPRAY_PUMP_6, 6, "Fungicide spray 6 (6)");
		count(ItemID.SLAYER_SPRAY_PUMP_7, 7, "Fungicide spray 7 (7)");
		count(ItemID.SLAYER_SPRAY_PUMP_8, 8, "Fungicide spray 8 (8)");
		count(ItemID.SLAYER_SPRAY_PUMP_9, 9, "Fungicide spray 9 (9)");
		count(ItemID.IRONWOOD_BLOWPIPE_EMPTY, 0, "Ironwood blowpipe (empty) (Empty)");
		count(ItemID.EMPTY_OGRE_BELLOWS, 0, "Ogre bellows (Empty)");
		count(ItemID.PENDANT_OF_ATES_EMPTY, 0, "Pendant of Ates (inert) (Inert)");
		count(ItemID.JEWL_NECKLACE_OF_PHOENIX, 1, "Phoenix necklace");
		count(ItemID.RING_OF_ENDURANCE_UNCHARGED, 0, "Ring of endurance (uncharged)");
		count(ItemID.ROSEWOOD_BLOWPIPE_EMPTY, 0, "Rosewood blowpipe (empty) (Empty)");
		count(ItemID.SAILORS_AMULET_EMPTY, 0, "Sailors' amulet (inert) (Inert)");
		count(ItemID.STRANGE_OLD_LOCKPICK_FULL, 50, "Strange old lockpick (full) (Full)");
		count(ItemID.TOME_OF_EARTH_UNCHARGED, 0, "Tome of Earth (empty) (Empty)");
		count(ItemID.TOME_OF_FIRE_UNCHARGED, 0, "Tome of Fire (empty) (Empty)");
		count(ItemID.TOME_OF_WATER_UNCHARGED, 0, "Tome of Water (empty) (Empty)");
		count(ItemID.WATERING_CAN_0, 0, "Watering can (Empty)");
		count(ItemID.XERIC_TALISMAN_EMPTY, 0, "Xeric's talisman (inert) (Inert)");
	}

	private KnownCharges()
	{
	}

	private static void count(int id, int charges, String wikiName)
	{
		ROWS.add(id);
		COUNTS.put(id, charges);
	}

	private static void unlimited(int id, String wikiName)
	{
		ROWS.add(id);
		UNLIMITED.add(id);
	}
}
