package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model




data class VideoDurationModel(
    val status: String,
    val chapters: List<Chapter>
)

data class Chapter(
    val chaptername: String,
    val chaptervideos: List<ChapterVideo>
)

data class ChapterVideo(
    val category_name: String,
    val seen_percent: Int
)

