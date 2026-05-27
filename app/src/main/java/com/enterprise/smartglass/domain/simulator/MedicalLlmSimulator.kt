package com.enterprise.smartglass.domain.simulator

import com.enterprise.smartglass.data.model.*
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.random.Random

/**
 * Simulates Medical LLM reasoning over the built prompt.
 * Returns a MedicalConclusion with confidence category and question if needed.
 */
class MedicalLlmSimulator @Inject constructor() {

    private val questionBank = listOf(
        DynamicQuestion(
            id = "Q1",
            text = "Are you experiencing any chest pain or tightness?",
            category = "Cardiac",
            simulatedResponse = "Yes, there's some pressure on my left side."
        ),
        DynamicQuestion(
            id = "Q2",
            text = "Can you describe your dizziness? Is it spinning or lightheadedness?",
            category = "Neurological",
            simulatedResponse = "It feels like the room is spinning slowly."
        ),
        DynamicQuestion(
            id = "Q3",
            text = "Are you experiencing shortness of breath at rest?",
            category = "Respiratory",
            simulatedResponse = "Yes, even sitting still I feel breathless."
        ),
        DynamicQuestion(
            id = "Q4",
            text = "Do you feel numbness or tingling in your limbs?",
            category = "Neurological",
            simulatedResponse = "My left arm feels a bit numb."
        ),
        DynamicQuestion(
            id = "Q5",
            text = "Have you had any recent falls or loss of balance?",
            category = "Orthopedic",
            simulatedResponse = "I stumbled twice this morning."
        ),
        DynamicQuestion(
            id = "Q6",
            text = "How long have you been feeling this way?",
            category = "General",
            simulatedResponse = "Since this morning, about 4 hours now."
        ),
        DynamicQuestion(
            id = "Q7",
            text = "Are you on any current medications?",
            category = "General",
            simulatedResponse = "Yes, blood pressure medication daily."
        )
    )

    private val scenarios = listOf(
        Triple(Disease.RESPIRATORY_DISTRESS, Department.PULMONOLOGY, Criticality.HIGH),
        Triple(Disease.CARDIAC_IRREGULARITY, Department.CARDIOLOGY, Criticality.CRITICAL),
        Triple(Disease.STROKE_SUSPICION, Department.NEUROLOGY, Criticality.CRITICAL),
        Triple(Disease.FATIGUE_SYNDROME, Department.GENERAL_MEDICINE, Criticality.LOW),
        Triple(Disease.DEHYDRATION, Department.EMERGENCY, Criticality.MODERATE),
        Triple(Disease.ANXIETY_EPISODE, Department.GENERAL_MEDICINE, Criticality.LOW)
    )

    private val recommendations = mapOf(
        Disease.RESPIRATORY_DISTRESS to "Administer supplemental O2. Prepare bronchodilator protocol.",
        Disease.CARDIAC_IRREGULARITY to "Immediate ECG required. Activate cardiac arrest protocol.",
        Disease.STROKE_SUSPICION to "Urgent CT scan required. Activate stroke protocol. Time is critical.",
        Disease.FATIGUE_SYNDROME to "Hydration and rest. Schedule follow-up in 24h.",
        Disease.DEHYDRATION to "IV fluid replacement. Monitor vitals every 15 minutes.",
        Disease.ANXIETY_EPISODE to "Calm environment. Breathing exercises. Psych consult if escalating."
    )

    private var sessionScenarioIndex = -1

    fun assignScenario() {
        sessionScenarioIndex = Random.nextInt(scenarios.size)
    }

    suspend fun reason(prompt: String, loopCount: Int): MedicalConclusion {
        val start = System.currentTimeMillis()
        // LLM reasoning latency (900ms)
        delay(900)

        if (sessionScenarioIndex < 0) assignScenario()
        val (disease, dept, baseCriticality) = scenarios[sessionScenarioIndex]

        // Confidence increases with loop count (more questions = more data)
        val baseConfidence = when (loopCount) {
            0 -> Random.nextInt(35, 60)
            1 -> Random.nextInt(55, 75)
            2 -> Random.nextInt(72, 88)
            else -> Random.nextInt(85, 97)
        }

        val category = when {
            baseConfidence >= 80 -> ConfidenceCategory.CONFIDENT
            baseConfidence >= 55 -> ConfidenceCategory.UNCERTAIN
            else -> ConfidenceCategory.INSUFFICIENT
        }

        return MedicalConclusion(
            disease = disease,
            department = dept,
            criticality = baseCriticality,
            confidencePercent = baseConfidence,
            confidenceCategory = category,
            recommendation = recommendations[disease] ?: "Consult attending physician immediately.",
            reasoningSummary = buildReasoningSummary(disease, baseConfidence),
            llmLatencyMs = System.currentTimeMillis() - start
        )
    }

    fun getNextQuestion(usedIds: Set<String>): DynamicQuestion {
        return questionBank.firstOrNull { it.id !in usedIds }
            ?: questionBank.random()
    }

    private fun buildReasoningSummary(disease: Disease, confidence: Int): String = when (disease) {
        Disease.RESPIRATORY_DISTRESS ->
            "Elevated breathing difficulty index (0.74) with cough markers detected. Respiratory instability score above threshold. SpO2 pattern suggests bronchospasm. Confidence: $confidence%"
        Disease.CARDIAC_IRREGULARITY ->
            "High facial stress correlation with chest pressure report. Irregular body imbalance pattern consistent with arrhythmia. Audio shows cardiac emergency cue pattern. Confidence: $confidence%"
        Disease.STROKE_SUSPICION ->
            "Unilateral body imbalance (0.81) combined with speech hesitation and confusion markers. Neurological distress pathway triggered. FAST criteria partially met. Confidence: $confidence%"
        Disease.FATIGUE_SYNDROME ->
            "Elevated fatigue level (0.76) with postural degradation. Voice weakness without acute emergency markers. No critical audio cues detected. Confidence: $confidence%"
        Disease.DEHYDRATION ->
            "Fatigue and postural instability without acute cardiac or respiratory markers. Voice stress moderate. Ambient environment indicators suggest heat/fluid deficit. Confidence: $confidence%"
        Disease.ANXIETY_EPISODE ->
            "High facial stress with voice stress correlation. Breathing pattern shows hyperventilation-type signature. No structural pathology markers. Confidence: $confidence%"
    }
}
