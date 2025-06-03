package com.medatisco.atisel.ui.view.ui.treatment

import androidx.annotation.DrawableRes
import com.medatisco.atisel.R

enum class SkinType(
    val rfValue: Float,
    val irValue: IntensityMode,
    @DrawableRes val imageId: Int,
    val title: String
) {
    BodyMassage(100f, IntensityMode.High, R.drawable.body_massage, "Body Massage"),
    Facial(60f, IntensityMode.Medium, R.drawable.facial, "Facial"),
    Rejuvenation(80f, IntensityMode.Medium, R.drawable.rejuvenation, "Rejuvenation")
}