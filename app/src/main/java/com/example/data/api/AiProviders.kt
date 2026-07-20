package com.example.data.api

data class AiModel(
    val id: String,
    val name: String,
    val description: String,
    val provider: String,
    val type: ModelType
)

enum class ModelType {
    SCRIPT_GENERATION,
    VIDEO_GENERATION,
    IMAGE_GENERATION,
    TEXT_TO_SPEECH
}

object AiProviders {
    val scriptModels = listOf(
        AiModel("gemini-3.5-flash", "Gemini 3.5 Flash", "Default ultra-fast text generation & reasoning", "Google DeepMind", ModelType.SCRIPT_GENERATION),
        AiModel("gemini-3.1-pro-preview", "Gemini 3.1 Pro (Preview)", "Advanced complex reasoning & cinematic script writing", "Google DeepMind", ModelType.SCRIPT_GENERATION)
    )

    val videoModels = listOf(
        AiModel("veo-3.1-fast-generate-preview", "Veo 3.1 Fast (Preview)", "General high-speed video clip synthesis", "Google DeepMind", ModelType.VIDEO_GENERATION),
        AiModel("veo-3.1-generate-preview", "Veo 3.1 HQ (Preview)", "High-quality, detailed cinematic video generation", "Google DeepMind", ModelType.VIDEO_GENERATION)
    )

    val imageModels = listOf(
        AiModel("gemini-2.5-flash-image", "Gemini 2.5 Flash Image", "High-speed custom visual asset synthesis", "Google DeepMind", ModelType.IMAGE_GENERATION),
        AiModel("gemini-3.1-flash-image-preview", "Gemini 3.1 Flash Image (Preview)", "High-fidelity concept art & 4K storyboard drawing", "Google DeepMind", ModelType.IMAGE_GENERATION)
    )

    val ttsModels = listOf(
        AiModel("gemini-2.5-flash-preview-tts", "Gemini 2.5 TTS (Preview)", "High-quality expressiveness & human-like speech", "Google DeepMind", ModelType.TEXT_TO_SPEECH),
        AiModel("star-speech-local", "StarSpeech Local Engine", "On-device speech synthesizer with low-latency rendering", "StarAI Local", ModelType.TEXT_TO_SPEECH)
    )
}
