package com.milliproductions.upthecount.models

import com.google.gson.annotations.SerializedName

// Define 'rawValue' as a constructor parameter
enum class Difficulty(val rawValue: String) {
    @SerializedName("Easy", alternate = ["easy", "EASY"])
    EASY("Easy"),

    @SerializedName("Medium", alternate = ["medium", "MEDIUM"])
    MEDIUM("Medium"),

    @SerializedName("Hard", alternate = ["hard", "HARD"])
    HARD("Hard"),

    @SerializedName("Expert", alternate = ["expert", "EXPERT"])
    EXPERT("Expert")
}