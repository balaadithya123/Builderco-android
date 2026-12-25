package com.balaadithya123.app1.ui.design

import com.balaadithya123.app1.R

/**
 * Single mapping from a category id/name to its Phosphor duotone drawable.
 * Never map icons by position. Unknown categories fall back to storefront.
 */
object CategoryIcons {

    fun materialIcon(category: String): Int {
        return when (normalize(category)) {
            "cement" -> R.drawable.ph_package_duotone
            "bricks", "bricks & blocks", "bricks and blocks", "blocks", "brick" -> R.drawable.ph_wall_duotone
            "steel", "steel & rods", "steel and rods", "tmt", "rods", "rebar" -> R.drawable.ph_ruler_duotone
            "sand", "aggregate", "aggregates", "gravel" -> R.drawable.ph_shovel_duotone
            "paint", "painting", "paints" -> R.drawable.ph_paint_bucket_duotone
            "electrical", "electricals", "electric", "wiring" -> R.drawable.ph_plug_duotone
            "plumbing", "plumbing supplies", "pipes", "pipe" -> R.drawable.ph_pipe_duotone
            "wood", "timber", "wood & timber", "wood and timber", "plywood" -> R.drawable.ph_stack_duotone
            "tiles", "tiles & flooring", "flooring" -> R.drawable.ph_cylinder_duotone
            else -> R.drawable.ph_storefront_duotone
        }
    }

    private fun normalize(raw: String): String =
        raw.trim().lowercase().replace(Regex("\\s+"), " ")
}
