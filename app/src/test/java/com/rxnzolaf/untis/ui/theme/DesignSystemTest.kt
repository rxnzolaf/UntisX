package com.rxnzolaf.untis.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemTest {
	@Test
	fun readableOn_keepsReadablePreferredColor() {
		assertEquals(Color.White, readableOn(Color.White, Color.Black))
	}

	@Test
	fun readableOn_alwaysReaches45ToOne() {
		for (value in 0..255 step 5) {
			val background = Color(value, value, value)
			assertTrue(contrastRatio(readableOn(background, background), background) >= 4.5f)
		}
	}
}
