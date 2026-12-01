/*
 * Copyright (C) 2026 Rafa Couto <caligari@treboada.net>
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Full licence text: LICENSE, at the root of this repository.
 */

package net.treboada.opensatfinder.settings

import net.treboada.opensatfinder.location.GeoPoint
import net.treboada.opensatfinder.pointing.SatelliteCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultFavouritesTest {
    @Test
    fun `every default satellite is one the catalogue carries`() {
        val catalogue = SatelliteCatalog.all.map { it.name }.toSet()

        assertEquals(
            "the catalogue no longer carries these defaults",
            emptySet<String>(),
            DEFAULT_FAVOURITES - catalogue,
        )
    }

    @Test
    fun `the defaults are spread over the sky, not clustered on one side`() {
        val longitudes = SatelliteCatalog.all.filter { it.name in DEFAULT_FAVOURITES }.map { it.longitudeDegrees }

        assertTrue("only ${longitudes.size} defaults resolve", longitudes.size >= 10)
        assertTrue("west of Greenwich: $longitudes", longitudes.any { it < -20f })
        assertTrue("east of Greenwich: $longitudes", longitudes.any { it > 20f })
    }

    @Test
    fun `without a position nothing can be seen, so the reset stars nothing`() {
        assertTrue(visibleDefaults(observer = null).isEmpty())
    }

    @Test
    fun `the reset stars the defaults this position can see`() {
        val galicia = GeoPoint.of(43.36, -8.40)!!

        val visible = visibleDefaults(galicia)

        assertTrue(
            "only ${visible.size} of ${DEFAULT_FAVOURITES.size} visible from Galicia",
            visible.size in 3 until DEFAULT_FAVOURITES.size,
        )
        assertTrue("the European neighbourhoods: $visible", "ASTRA 1P (SES-24)" in visible)
        assertTrue("the American slots sit below the horizon from here: $visible", "DIRECTV 8" !in visible)
    }

    @Test
    fun `the reset follows the position, not the list`() {
        val saoPaulo = GeoPoint.of(-23.55, -46.63)!!

        val visible = visibleDefaults(saoPaulo)

        assertTrue("the American slots: $visible", "DIRECTV 8" in visible)
        assertTrue("the Asian slots sit below the horizon from Brazil: $visible", "TURKSAT 4A" !in visible)
    }
}
