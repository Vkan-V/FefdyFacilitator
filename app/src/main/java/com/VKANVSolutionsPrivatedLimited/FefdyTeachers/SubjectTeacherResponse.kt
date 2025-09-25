package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

data class SubjectTeacherResponse(
    val subjectteacher: List<StandardTeacherResponse>
)

data class StandardTeacherResponse(
    val standard: String,
    val sections: Map<String, SectionTeacherResponse>
)

data class SectionTeacherResponse(
    val section: String,
    val subject: List<String>
)

