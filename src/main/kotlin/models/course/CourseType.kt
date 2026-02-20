package models.course

import org.springframework.security.crypto.keygen.KeyGenerators.string


data class CourseType(
    val id: Int,
    val type: String,
    val description: String?,
)