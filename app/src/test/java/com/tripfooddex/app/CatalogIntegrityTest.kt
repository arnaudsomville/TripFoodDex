package com.tripfooddex.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogIntegrityTest {
    @Test fun specialtyIdsAreUnique() {
        assertEquals(foods.size, foods.map { it.id }.toSet().size)
    }

    @Test fun requestedCountriesArePresent() {
        val countries = foods.map { it.country }.toSet()
        assertTrue("Peru missing", "Peru" in countries)
        assertTrue("Finland missing", "Finland" in countries)
        assertTrue("Italy missing", "Italy" in countries)
    }

    @Test fun portugalHasExpandedCoverage() {
        assertTrue("Portugal catalogue should contain at least 60 specialties", foods.count { it.country == "Portugal" } >= 60)
    }

    @Test fun catalogueHasGlobalCoverage() {
        assertTrue("Expected at least 400 specialties", foods.size >= 400)
        assertTrue("Expected at least 13 countries", foods.map { it.country }.toSet().size >= 13)
    }

    @Test fun everyCountryHasAtLeastThirtySpecialties() {
        val counts = foods.groupingBy { it.country }.eachCount()
        counts.forEach { (country, count) ->
            assertTrue("$country has only $count specialties", count >= 30)
        }
    }

    @Test fun everySpecialtyHasArtwork() {
        assertTrue("Every specialty should have bundled artwork", foods.all { it.artwork != null })
    }

    @Test fun localCurrenciesArePresent() {
        val currencies = foods.associate { it.country to it.currency }
        assertEquals("€", currencies["Portugal"])
        assertEquals("S/", currencies["Peru"])
        assertEquals("¥", currencies["Japan"])
        assertEquals("₹", currencies["India"])
    }
}
