package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.EnumSet;
import java.util.Set;
import org.junit.Test;

public class ChargeMessageTest
{
	private static final Set<ChargedItem> CARRIED = EnumSet.allOf(ChargedItem.class);

	@Test
	public void theCheckOfAGiantsoulAmuletGivesItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 523),
			ChargeMessage.parse("Your Giantsoul amulet has 523 charges left powering it.", CARRIED::contains));
	}

	@Test
	public void aCountWithDigitGroupsGivesTheWholeNumber()
	{
		assertEquals(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 16000),
			ChargeMessage.parse("Your Giantsoul amulet has 16,000 charges left powering it.", CARRIED::contains));
	}

	@Test
	public void aChargeOfTheGiantsoulAmuletGivesItsNewTotal()
	{
		assertEquals(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 1),
			ChargeMessage.parse("You add 1 charge to your Giantsoul amulet, giving it a total of 1 charge.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 530),
			ChargeMessage.parse("You add 7 charges to your Giantsoul amulet, giving it a total of 530 charges.", CARRIED::contains));
	}

	@Test
	public void theLastChargeOfTheGiantsoulAmuletGivesNoCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.GIANTSOUL_AMULET, 0),
			ChargeMessage.parse("You have no remaining charges in your Giantsoul amulet.", CARRIED::contains));
	}

	@Test
	public void aMessageCountsOnlyForAnItemThatThePlayerCarries()
	{
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 523),
			ChargeMessage.parse("Your book has 523 charges left.", CARRIED::contains));
		assertNull(ChargeMessage.parse("Your book has 523 charges left.", item -> false));
	}

	@Test
	public void aTeleportWithTheChronicleGivesTheChargesLeft()
	{
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 522),
			ChargeMessage.parse("You have 522 charges left in your book.", CARRIED::contains));
	}

	@Test
	public void theWordOneGivesOneCharge()
	{
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 1),
			ChargeMessage.parse("You have one charge left in your book.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 1),
			ChargeMessage.parse("You add a single charge to your book. It now has one charge.", CARRIED::contains));
	}

	@Test
	public void aFullOrAnEmptyChronicleGivesItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 1000),
			ChargeMessage.parse("Your book is fully charged! It has 1,000 charges already.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 0),
			ChargeMessage.parse("Your book has run out of charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.CHRONICLE, 0),
			ChargeMessage.parse("Your book does not have any charges. Purchase some Teleport Cards from Diango.",
				CARRIED::contains));
	}

	@Test
	public void anotherMessageGivesNothing()
	{
		assertNull(ChargeMessage.parse("Oh dear, you are dead!", CARRIED::contains));
		assertNull(ChargeMessage.parse(null, CARRIED::contains));
	}
}
