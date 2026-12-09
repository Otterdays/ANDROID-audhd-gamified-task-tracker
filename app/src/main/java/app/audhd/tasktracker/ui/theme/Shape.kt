package app.audhd.tasktracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Geometry-Means-Role shapes (DESIGN.md):
 * - extraSmall (8dp): concrete time/duration badges
 * - small (10dp): inline action buttons & clock anchor
 * - medium (14dp): task & routine cards
 * - large (16dp): Extended FAB & filter chips
 * - extraLarge (24dp): modal bottom sheets
 */
val QuietWayfinderShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
