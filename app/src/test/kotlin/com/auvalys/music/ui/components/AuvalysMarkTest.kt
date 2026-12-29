package com.auvalys.music.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The logo pictures are in the app, and the loader's values stay in range. */
class AuvalysMarkTest {
    @Test
    fun brandPicturesAreInTheApp() {
        val pictures =
            listOf(
                "drawable-nodpi/wotaku_mark.png",
                "drawable-xxxhdpi/brand_tile.png",
                "drawable-xxxhdpi/ic_launcher_background.png",
                "drawable-xxxhdpi/ic_launcher_monochrome.png",
                "drawable-xxxhdpi/ic_notification.png",
            )
        for (picture in pictures) assertTrue(picture, File("src/main/res/$picture").isFile)
    }

    @Test
    fun theBoxHasThePictureProportions() {
        assertEquals(632f / 414f, AuvalysMark.BOX_W / AuvalysMark.BOX_H, 0.001f)
    }

    @Test
    fun loaderLevelsStayInRange() {
        for (step in 0..20) {
            for (value in AuvalysMark.levels(step / 20f, 0.55f)) assertTrue(value in 0.549f..1.001f)
        }
    }
}
