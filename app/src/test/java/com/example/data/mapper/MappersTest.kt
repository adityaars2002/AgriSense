package com.example.data.mapper

import com.example.data.remote.dto.CropDto
import com.example.data.remote.dto.DiseaseItemDto
import com.example.data.remote.dto.DiseasePredictionDataDto
import com.example.data.remote.dto.DiseasePredictionDto
import com.example.data.remote.dto.DiseasePredictionResponseDto
import com.example.data.remote.dto.RecommendationDataDto
import com.example.data.remote.dto.RecommendationInputDto
import com.example.data.remote.dto.RecommendationItemDto
import com.example.data.remote.dto.PaginatedCropResponseDto
import com.example.data.remote.dto.PaginationDto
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
    fun `recommendationResponseDto with nested recommendations maps correctly`() {
        val dto = RecommendationResponseDto(
            success = true,
            data = RecommendationDataDto(
                id = 15,
                createdAt = "2026-10-05T02:45:02.370658+05:30",
                input = RecommendationInputDto(
                    nitrogen = 90.0,
                    phosphorus = 42.0,
                    potassium = 43.0,
                    temperature = 20.8,
                    humidity = 82.0,
                    ph = 6.5,
                    rainfall = 200.0
                ),
                recommendations = listOf(
                    RecommendationItemDto(
                        rank = 1,
                        crop = CropDto(
                            id = 21,
                            name = "rice",
                            scientificName = "Oryza sativa",
                            description = "A staple cereal grain requiring submerged conditions.",
                            soilType = "Heavy clay or clay loam"
                        ),
                        score = 0.8903
                    ),
                    RecommendationItemDto(
                        rank = 2,
                        crop = CropDto(
                            id = 9,
                            name = "jute",
                            scientificName = "Corchorus"
                        ),
                        score = 0.0958
                    ),
                    RecommendationItemDto(
                        rank = 3,
                        crop = CropDto(
                            id = 18,
                            name = "papaya",
                            scientificName = "Carica papaya"
                        ),
                        score = 0.0139
                    )
                )
            )
        )

        val domain = dto.toDomain()

        assertEquals("Rice", domain.recommendedCrop)
        assertEquals(0.8903, domain.confidence ?: 0.0, 0.0001)
        assertEquals(21, domain.cropId)
        assertEquals(3, domain.recommendations.size)

        assertEquals(1, domain.recommendations[0].rank)
        assertEquals("Rice", domain.recommendations[0].cropName)
        assertEquals(0.8903, domain.recommendations[0].score, 0.0001)

        assertEquals(2, domain.recommendations[1].rank)
        assertEquals("Jute", domain.recommendations[1].cropName)
        assertEquals(0.0958, domain.recommendations[1].score, 0.0001)

        assertEquals(3, domain.recommendations[2].rank)
        assertEquals("Papaya", domain.recommendations[2].cropName)
        assertEquals(0.0139, domain.recommendations[2].score, 0.0001)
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
        assertEquals(3, domain.top3.size)
        assertTrue(domain.top3[2].isHealthy)
    }

    @Test
    fun `diseasePredictionResponseDto with nested data maps correctly`() {
        val dto = DiseasePredictionResponseDto(
            success = true,
            data = DiseasePredictionDataDto(
                prediction = DiseasePredictionDto(
                    className = "Apple___healthy",
                    crop = "Apple",
                    disease = "healthy",
                    status = "healthy",
                    score = 0.9999991655349731
                ),
                top3 = listOf(
                    DiseasePredictionDto(
                        className = "Apple___healthy",
                        crop = "Apple",
                        disease = "healthy",
                        status = "healthy",
                        score = 0.9999991655349731
                    ),
                    DiseasePredictionDto(
                        className = "Soybean___healthy",
                        crop = "Soybean",
                        disease = "healthy",
                        status = "uncertain",
                        score = 8.687354124958802e-07
                    ),
                    DiseasePredictionDto(
                        className = "Grape___healthy",
                        crop = "Grape",
                        disease = "healthy",
                        status = "uncertain",
                        score = 1.5640669204231017e-08
                    )
                )
            )
        )

        val domain = dto.toDomain()

        assertEquals("Apple", domain.topPrediction.crop)
        assertEquals("healthy", domain.topPrediction.disease)
        assertEquals("Healthy", domain.topPrediction.diseaseFormatted)
        assertEquals("healthy", domain.topPrediction.status)
        assertEquals("Apple___healthy", domain.topPrediction.className)
        assertTrue(domain.topPrediction.isHealthy)
        assertEquals(0.9999991655349731, domain.topPrediction.score, 0.0000001)

        assertEquals(3, domain.top3.size)
        assertEquals("Apple", domain.top3[0].crop)
        assertEquals("Soybean", domain.top3[1].crop)
        assertEquals("Grape", domain.top3[2].crop)
        assertEquals("uncertain", domain.top3[1].status)
        assertEquals("uncertain", domain.top3[2].status)
    }

    @Test
    fun `paginatedCropResponseDto with data list maps correctly`() {
        val dto = PaginatedCropResponseDto(
            success = true,
            data = listOf(
                CropDto(
                    id = 1,
                    name = "apple",
                    scientificName = "Malus domestica",
                    description = "A popular fruit grown in temperate climates.",
                    soilType = "Well-drained loam",
                    minPh = 5.5,
                    maxPh = 6.5,
                    waterRequirement = "Moderate",
                    growingDuration = "3-5 years to first fruit"
                ),
                CropDto(
                    id = 2,
                    name = "banana",
                    scientificName = "Musa spp.",
                    description = "A tropical fruit requiring warm temperatures.",
                    soilType = "Deep, rich, well-drained loamy soil",
                    minPh = 5.5,
                    maxPh = 7.0,
                    waterRequirement = "High",
                    growingDuration = "9-12 months"
                )
            ),
            pagination = PaginationDto(count = 22, next = null, previous = null)
        )

        val cropList = dto.getCropList()
        assertEquals(2, cropList.size)

        val appleDomain = cropList[0].toDomain()
        assertEquals(1, appleDomain.id)
        assertEquals("Apple", appleDomain.name)
        assertEquals("Malus domestica", appleDomain.scientificName)
        assertEquals("Moderate", appleDomain.waterRequirement)
        assertEquals("3-5 years to first fruit", appleDomain.growthDuration)

        val bananaDomain = cropList[1].toDomain()
        assertEquals(2, bananaDomain.id)
        assertEquals("Banana", bananaDomain.name)
        assertEquals("Musa spp.", bananaDomain.scientificName)
        assertEquals("High", bananaDomain.waterRequirement)
        assertEquals("9-12 months", bananaDomain.growthDuration)
    }
}
