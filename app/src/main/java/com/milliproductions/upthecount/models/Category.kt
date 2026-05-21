package com.milliproductions.upthecount.models

enum class CategoryType {
    sealed, open
}

data class Category(
    val name: String,
    val type: CategoryType,
    val difficulty: Difficulty,
    val tags: List<String>,
    val answers: List<String>
) {
    // Computed property — no backing field — Gson cannot touch it.
    // Category names are unique in your JSON, so this works as a stable id.
    val id: String get() = name

    val isSealed: Boolean
        get() = type == CategoryType.sealed

    val totalCount: Int?
        get() = if (type == CategoryType.sealed) answers.size else null

    val hasSweepBonus: Boolean
        get() = type == CategoryType.sealed

    val sortedAnswers: List<String>
        get() = answers.sorted()
}