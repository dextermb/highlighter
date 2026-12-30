package com.dextermb.highlighter.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.EnumSet;
import java.util.Collections;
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

	@Test
	public void theCheckOfXericsTalismanGivesItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 523),
			ChargeMessage.parse("The talisman has 523 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 1),
			ChargeMessage.parse("The talisman has one charge.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 0),
			ChargeMessage.parse("The talisman has no charges.", CARRIED::contains));
	}

	@Test
	public void aDialogBoxOfXericsTalismanGivesItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 523),
			ChargeMessage.parse("Your talisman now has<br><col=ff0000>523</col> charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 1000),
			ChargeMessage.parse("The talisman is full.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 0),
			ChargeMessage.parse("You remove a lizard fang from your talisman.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.XERIC_TALISMAN, 0),
			ChargeMessage.parse("You remove 5 lizard fangs from your talisman.", CARRIED::contains));
	}

	@Test
	public void aMessageThatTwoCarriedItemsMatchGivesNothing()
	{
		String check = "The amulet has 40 charges.";
		assertEquals(new ChargeMessage(ChargedItem.SAILORS_AMULET, 40),
			ChargeMessage.parse(check, Collections.singleton(ChargedItem.SAILORS_AMULET)::contains));
		assertEquals(new ChargeMessage(ChargedItem.COWBELL_AMULET, 40),
			ChargeMessage.parse(check, Collections.singleton(ChargedItem.COWBELL_AMULET)::contains));
		assertNull(ChargeMessage.parse(check, CARRIED::contains));
	}

	@Test
	public void theMessagesOfThePendantOfAtesGiveItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 0),
			ChargeMessage.parse("The pendant has no charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 1),
			ChargeMessage.parse("The pendant has 1 charge.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 523),
			ChargeMessage.parse("The pendant has 523 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 530),
			ChargeMessage.parse("Your add 7 frozen tears to your pendant. It now has 530 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 530),
			ChargeMessage.parse("You add 7 frozen tears to your pendant. It now has 530 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 1000),
			ChargeMessage.parse("The pendant is already fully charged.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PENDANT_OF_ATES, 0),
			ChargeMessage.parse("You uncharge your pendant by removing 530 frozen tears from it.", CARRIED::contains));
	}

	@Test
	public void theMessagesOfTheRingOfShadowsGiveItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 1),
			ChargeMessage.parse("Your ring of shadows has 1 charge remaining.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 523),
			ChargeMessage.parse("Your ring of shadows has 523 charges remaining.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 1),
			ChargeMessage.parse("You add 1 charge to the ring of shadows.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 20),
			ChargeMessage.parse("You add 20 charges to the ring of shadows.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 543),
			ChargeMessage.parse("You add 20 charges to the ring of shadows. It now has 543 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 1000),
			ChargeMessage.parse("The ring of shadows is already fully charged.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.RING_OF_SHADOWS, 0),
			ChargeMessage.parse("You fully uncharge your ring of shadows, regaining the runes used to charge it.",
				CARRIED::contains));
	}

	@Test
	public void theOtherMessagesOfTheTwoAmuletsGiveTheirCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.SAILORS_AMULET, 25),
			ChargeMessage.parse("You add 5 charges to your amulet. It now has 25 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.COWBELL_AMULET, 25),
			ChargeMessage.parse("You add 5 air runes to your amulet. It now has 25 charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.COWBELL_AMULET, 0),
			ChargeMessage.parse("Your amulet has run out of charges.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.COWBELL_AMULET, 0),
			ChargeMessage.parse("You uncharge your amulet by removing 25 air runes from it.", CARRIED::contains));
	}

	@Test
	public void theMessagesOfThePharaohsSceptreGiveItsCharges()
	{
		assertEquals(new ChargeMessage(ChargedItem.PHARAOHS_SCEPTRE, 1),
			ChargeMessage.parse("Your sceptre has 1 charge left.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PHARAOHS_SCEPTRE, 87),
			ChargeMessage.parse("Your sceptre has 87 charges left.", CARRIED::contains));
		assertEquals(new ChargeMessage(ChargedItem.PHARAOHS_SCEPTRE, 0),
			ChargeMessage.parse("Your sceptre has run out of charges. Talk to the Guardian Mummy in the Jalsavrah"
				+ " Pyramid to recharge it.", CARRIED::contains));
	}
}
