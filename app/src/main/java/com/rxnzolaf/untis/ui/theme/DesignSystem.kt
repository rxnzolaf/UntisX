package com.rxnzolaf.untis.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The spacing scale. Screens use these instead of literal dp values. */
object Spacing {
	val xs = 4.dp
	val s = 8.dp
	val m = 12.dp
	val l = 16.dp
	val xl = 24.dp
	val xxl = 32.dp
}

object Sizes {
	val minTouch = 48.dp
	val iconSmall = 16.dp
	val icon = 24.dp
	val statusChip = 14.dp
	val statusBorder = 2.dp
	val statusBar = 4.dp
	val drawerWidth = 320.dp
	/** Forms and lists don't stretch further than this on wide screens */
	val contentMaxWidth = 600.dp
}

val UntisShapes = Shapes(
	extraSmall = RoundedCornerShape(8.dp),
	small = RoundedCornerShape(12.dp),
	medium = RoundedCornerShape(16.dp),
	large = RoundedCornerShape(20.dp),
	extraLarge = RoundedCornerShape(28.dp),
)

private val base = Typography()

val UntisTypography = base.copy(
	headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
	headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
	titleLarge = base.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
	titleMedium = base.titleMedium.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
	titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Medium),
)

internal val StandardLightColorScheme = lightColorScheme(
	primary = Color(0xFF3D5AC8),
	onPrimary = Color(0xFFFFFFFF),
	primaryContainer = Color(0xFFDDE3FF),
	onPrimaryContainer = Color(0xFF0B1E66),
	secondary = Color(0xFF555E7A),
	onSecondary = Color(0xFFFFFFFF),
	secondaryContainer = Color(0xFFE1E5F5),
	onSecondaryContainer = Color(0xFF151C33),
	tertiary = Color(0xFF006A72),
	onTertiary = Color(0xFFFFFFFF),
	tertiaryContainer = Color(0xFFC7EEF2),
	onTertiaryContainer = Color(0xFF002023),
	error = Color(0xFFB3261E),
	onError = Color(0xFFFFFFFF),
	errorContainer = Color(0xFFF9DEDC),
	onErrorContainer = Color(0xFF410E0B),
	background = Color(0xFFFAFAFC),
	onBackground = Color(0xFF1A1C22),
	surface = Color(0xFFFAFAFC),
	onSurface = Color(0xFF1A1C22),
	surfaceVariant = Color(0xFFEDEEF3),
	onSurfaceVariant = Color(0xFF565B66),
	outline = Color(0xFF767B87),
	outlineVariant = Color(0xFFDADCE3),
	surfaceBright = Color(0xFFFFFFFF),
	surfaceDim = Color(0xFFDCDDE3),
	surfaceContainerLowest = Color(0xFFFFFFFF),
	surfaceContainerLow = Color(0xFFFFFFFF),
	surfaceContainer = Color(0xFFF2F3F7),
	surfaceContainerHigh = Color(0xFFECEDF2),
	surfaceContainerHighest = Color(0xFFE5E7EC),
)

internal val StandardDarkColorScheme = darkColorScheme(
	primary = Color(0xFFAFC0FF),
	onPrimary = Color(0xFF0E2478),
	primaryContainer = Color(0xFF283C9A),
	onPrimaryContainer = Color(0xFFDDE3FF),
	secondary = Color(0xFFBFC6E2),
	onSecondary = Color(0xFF29304A),
	secondaryContainer = Color(0xFF3F4661),
	onSecondaryContainer = Color(0xFFDDE2FF),
	tertiary = Color(0xFF83D3DC),
	onTertiary = Color(0xFF00363B),
	tertiaryContainer = Color(0xFF004F55),
	onTertiaryContainer = Color(0xFFC7EEF2),
	error = Color(0xFFFFB4AB),
	onError = Color(0xFF690005),
	errorContainer = Color(0xFF93000A),
	onErrorContainer = Color(0xFFFFDAD6),
	background = Color(0xFF111318),
	onBackground = Color(0xFFE4E6EC),
	surface = Color(0xFF111318),
	onSurface = Color(0xFFE4E6EC),
	surfaceVariant = Color(0xFF262A33),
	onSurfaceVariant = Color(0xFFB9BECA),
	outline = Color(0xFF8A8F9B),
	outlineVariant = Color(0xFF333843),
	surfaceBright = Color(0xFF373A42),
	surfaceDim = Color(0xFF111318),
	surfaceContainerLowest = Color(0xFF0C0E12),
	surfaceContainerLow = Color(0xFF1B1E25),
	surfaceContainer = Color(0xFF1F222A),
	surfaceContainerHigh = Color(0xFF292D36),
	surfaceContainerHighest = Color(0xFF343842),
)

/** Pure black background with slightly raised containers, so cards and dialogs stay visible. */
internal fun ColorScheme.oled(): ColorScheme = copy(
	background = Color.Black,
	surface = Color.Black,
	surfaceDim = Color.Black,
	surfaceContainerLowest = Color.Black,
	surfaceContainerLow = Color(0xFF101216),
	surfaceContainer = Color(0xFF14161B),
	surfaceContainerHigh = Color(0xFF1C1F25),
	surfaceContainerHighest = Color(0xFF262A31),
)

/** Colors marking cancelled lessons, exams and substitutions. */
data class StatusColors(
	val cancelled: Color,
	val exam: Color,
	val irregular: Color,
)

enum class ThemeKind { STANDARD, GAMING, LEGACY }

data class UntisThemeInfo(
	val kind: ThemeKind = ThemeKind.STANDARD,
	val status: StatusColors = LightStatusColors,
)

internal val LightStatusColors = StatusColors(Color(0xFFB3261E), Color(0xFF7B2CBF), Color(0xFF00658A))
internal val DarkStatusColors = StatusColors(Color(0xFFFFB4AB), Color(0xFFD9B3FF), Color(0xFF7FD3F5))
internal val GamingStatusColors = StatusColors(Color(0xFFFF4D6D), Color(0xFFD946EF), Color(0xFF22D3EE))
internal val LegacyStatusColors = StatusColors(Color(0xFFC9372C), Color(0xFF7B2CBF), Color(0xFF1B6C9E))

val LocalUntisTheme = staticCompositionLocalOf { UntisThemeInfo() }

/** WCAG contrast ratio of two opaque colors */
fun contrastRatio(a: Color, b: Color): Float {
	val la = a.luminance() + 0.05f
	val lb = b.luminance() + 0.05f
	return if (la > lb) la / lb else lb / la
}

/**
 * Returns [preferred] if it has a contrast of at least 4.5:1 against all [backgrounds],
 * otherwise black or white, whichever is better readable on all of them.
 */
fun readableOn(preferred: Color, vararg backgrounds: Color): Color {
	fun worst(color: Color) = backgrounds.minOf { contrastRatio(color.compositeOver(it), it) }

	return when {
		preferred != Color.Unspecified && worst(preferred) >= 4.5f -> preferred
		worst(Color.Black) >= worst(Color.White) -> Color.Black
		else -> Color.White
	}
}
