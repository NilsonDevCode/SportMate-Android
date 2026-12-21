package com.sportmate.android.ui.explore.filter

import com.sportmate.android.R
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.SportCategory
import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExploreFiltersTest {
    @Test
    fun mapsValidFiltersWithoutChangingContract() {
        val filters = ExploreFilters(
            text = " Running ", locationQuery = "Elche",
            location = LocationBo(2L, "Elche", 3L, "Elche", "Alicante", listOf("03201")),
            postalCode = "03201", sportId = 1L, category = SportCategory.ATHLETICS_ENDURANCE,
            organizer = EventOrganizerType.MUNICIPAL, from = "2027-01-15", to = "2027-01-16",
            availableOnly = true,
        )
        assertNull(filters.validationError())
        val result = filters.toBo()
        assertEquals("Running", result.text)
        assertEquals(2L, result.municipalityId)
        assertEquals(3L, result.localityId)
        assertEquals("03201", result.postalCode)
        assertEquals(1L, result.sportId)
        assertEquals(SportCategory.ATHLETICS_ENDURANCE, result.category)
        assertEquals(EventOrganizerType.MUNICIPAL, result.organizerType)
        assertEquals(Instant.parse("2027-01-15T00:00:00Z"), result.from)
        assertEquals(Instant.parse("2027-01-16T00:00:00Z"), result.to)
        assertEquals(true, result.availableOnly)
    }

    @Test
    fun rejectsInvalidTextPostalDateAndUnselectedLocation() {
        assertEquals(R.string.explore_invalid_text, ExploreFilters(text = "x".repeat(121)).validationError())
        assertEquals(R.string.explore_invalid_postal, ExploreFilters(postalCode = "1234").validationError())
        assertEquals(R.string.explore_invalid_date, ExploreFilters(from = "2027-02-30").validationError())
        assertEquals(R.string.explore_invalid_range, ExploreFilters(from = "2027-01-16", to = "2027-01-15").validationError())
        assertEquals(R.string.explore_select_location, ExploreFilters(locationQuery = "Elche").validationError())
    }

    @Test
    fun emptyFiltersDoNotRestrictResults() {
        assertEquals(com.sportmate.android.domain.model.EventFilterBo(), ExploreFilters().toBo())
    }
}
