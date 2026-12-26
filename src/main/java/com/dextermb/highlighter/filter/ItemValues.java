package com.dextermb.highlighter.filter;

import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class ItemValues
{
	int id;
	String name;
	int quantity;
	int unnotedId;
	boolean noted;
	int gePrice;
	int haPrice;
	Ownership ownership;
	Integer ticksToDespawn;
	Integer charges;
	boolean unlimitedCharges;
	boolean canHaveCharges;
	boolean canDegrade;
	boolean tradeable;
	@Builder.Default
	Place place = Place.GROUND;
}
