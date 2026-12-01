package com.itz0cat.kat;

import com.itz0cat.kat.module.chat.ChatFilterModule;
import com.itz0cat.kat.module.chat.CompactChatModule;
import com.itz0cat.kat.module.chat.MentionHighlightModule;
import com.itz0cat.kat.module.utility.PaymentToastModule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Phase5LogicTest {
	@Test
	void chatFilterMatchesWordsAndRegex() {
		List<String> rules = List.of("spam", "/^\\[Ad\\]/");
		assertTrue(ChatFilterModule.matchesAny("Buy cheap Spam now", rules, false));
		assertTrue(ChatFilterModule.matchesAny("[ad] Join server", rules, false));
		assertFalse(ChatFilterModule.matchesAny("Hello friends!", rules, false));
	}

	@Test
	void mentionHighlightDetectsSelfAndKeywords() {
		assertTrue(MentionHighlightModule.shouldHighlight("Hey Itz0Cat check this", "Itz0Cat", true, List.of()));
		assertTrue(MentionHighlightModule.shouldHighlight("Anyone want diamonds?", "Itz0Cat", true, List.of("diamonds")));
		assertFalse(MentionHighlightModule.shouldHighlight("Good morning", "Itz0Cat", true, List.of("diamonds")));
	}

	@Test
	void compactChatCountsConsecutiveDuplicates() {
		CompactChatModule compact = new CompactChatModule();
		compact.setEnabled(true, false);
		assertFalse(compact.isConsecutiveDuplicate("Welcome!"));
		assertTrue(compact.isConsecutiveDuplicate("Welcome!"));
		assertEquals(2, compact.getRepeatCount());
		assertTrue(compact.isConsecutiveDuplicate("Welcome!"));
		assertEquals(3, compact.getRepeatCount());
		assertFalse(compact.isConsecutiveDuplicate("Another message"));
		assertEquals(1, compact.getRepeatCount());
	}

	@Test
	void paymentToastParsesAmountsSuffixesAndFormats() {
		var p1 = PaymentToastModule.parseMessage("$2,000 has been received from NOT_bunny67", "", true);
		assertNotNull(p1);
		assertTrue(p1.received());
		assertEquals(2000.0, p1.amount(), 1e-6);
		assertEquals("NOT_bunny67", p1.player());
		assertEquals("$2,000", PaymentToastModule.formatMoney(p1.amount(), true));
		assertEquals("$2000", PaymentToastModule.formatMoney(p1.amount(), false));

		var p2 = PaymentToastModule.parseMessage("$1.5M has been received from Steve_1", "", true);
		assertNotNull(p2);
		assertEquals(1_500_000.0, p2.amount(), 1e-6);
		assertEquals("Steve_1", p2.player());

		var p3 = PaymentToastModule.parseMessage("You paid Alex $250k", "", true);
		assertNotNull(p3);
		assertFalse(p3.received());
		assertEquals(250_000.0, p3.amount(), 1e-6);
		assertEquals("Alex", p3.player());
	}
}
