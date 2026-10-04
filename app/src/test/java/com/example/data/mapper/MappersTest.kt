package com.example.data.mapper

import com.example.data.remote.dto.CropDto
import com.example.data.remote.dto.DiseaseItemDto
import com.example.data.remote.dto.DiseasePredictionResponseDto
import com.example.data.remote.dto.RecommendationResponseDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    @Test
    fun `cropDto toDomain maps correctly`() {
        val dto = CropDto(
            id = 1,
            name = "rice",
            category = "Cereal",
            scientificName = "Oryza sativa",
            description = "Major cereal grain",
            nitrogenMin = 60.0,
            nitrogenMax = 100.0,
            growthDuration = "120 days",
            season = "Kharif"
        )

        val domain = dto.toDomain()

        assertEquals(1, domain.id)
        assertEquals("Rice", domain.name)
        assertEquals("Cereal", domain.category)
        assertEquals("Oryza sativa", domain.scientificName)
        assertEquals(60.0..100.0, domain.nitrogenRange)
    }

    @Test
    fun `recommendationResponseDto toDomain maps correctly`() {
        val dto = RecommendationResponseDto(
            recommendedCrop = "cotton",
            confidence = 0.95,
            cropId = 5,
            message = "High suitability"
        )

        val domain = dto.toDomain()

        assertEquals("Cotton", domain.recommendedCrop)
        assertEquals(0.95, domain.confidence ?: 0.0, 0.001)
        assertEquals(5, domain.cropId)
        assertEquals("High suitability", domain.message)
    }

    @Test
    fun `diseasePredictionResponseDto toDomain maps correctly`() {
        val dto = DiseasePredictionResponseDto(
            prediction = DiseaseItemDto(
                crop = "Tomato",
                disease = "Early Blight",
                status = "Diseased",
                score = 0.94
            ),
            top3 = listOf(
                DiseaseItemDto(crop = "Tomato", disease = "Early Blight", status = "Diseased", score = 0.94),
                DiseaseItemDto(crop = "Tomato", disease = "Late Blight", status = "Diseased", score = 0.04),
                DiseaseItemDto(crop = "Tomato", disease = "Healthy", status = "Healthy", score = 0.02)
            )
        )

        val domain = dto.toDomain()

        assertEquals("Tomato", domain.topPrediction.crop)
        assertEquals("Early Blight", domain.topPrediction.disease)
        assertFalse(domain.topPrediction.isHealthy)
        assertEquals("94.0%", domain.topPrediction.confidencePercentage)
        assertEquals(3, domain.top3.size)
        assertTrue(domain.top3[2].isHealthy)
    }
}
