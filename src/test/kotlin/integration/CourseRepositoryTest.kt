package integration

import domain.model.course.Course
import domain.repository.course.CourseRepository
import infrastructure.database.*
import infrastructure.repository.course.CourseRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.dao.exceptions.EntityNotFoundException
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.sql.SQLException

class CourseRepositoryTest : BaseRepositoryTest() {

    private val repository: CourseRepository = CourseRepositoryImpl()

    @BeforeEach
    override fun initializeSchema() {
        transaction {
            ModuleProgressTable.deleteAll()
            PracticeTable.deleteAll()
            ModuleTable.deleteAll()
            UserCourseTable.deleteAll()
            CourseTable.deleteAll()
            CourseTypesTable.deleteAll()
            UserTable.deleteAll()
            StreakTable.deleteAll()
        }
    }

    private suspend fun createCourseType(
        type: CourseTypes = CourseTypes.Education,
        description: String? = "Educational courses",
        color: String = "#FF5733"
    ): CourseTypesEntity {
        return transaction {
            CourseTypesEntity.new {
                this.name = type
                this.description = description
                this.color = color
            }
        }
    }

    private suspend fun createUser(): Int {
        return transaction {
            UserTable.insert {
                it[name] = "Test User"
                it[email] = "test${System.currentTimeMillis()}@test.com"
                it[password] = "password"
            } get UserTable.id
        }.value
    }

    @Test
    fun `should create course with different difficulty levels`() = runBlocking {
        // Arrange
        val type = createCourseType()

        // Act
        val easy = repository.create(
            title = "Easy Course",
            description = "Beginner friendly",
            difficulty = DifficultyType.EASY,
            typeId = type.id.value
        )

        val medium = repository.create(
            title = "Medium Course",
            description = "Intermediate level",
            difficulty = DifficultyType.MEDIUM,
            typeId = type.id.value
        )

        val hard = repository.create(
            title = "Hard Course",
            description = "Advanced topics",
            difficulty = DifficultyType.HARD,
            typeId = type.id.value
        )

        // Assert
        assertEquals(DifficultyType.EASY, easy.difficulty)
        assertEquals(DifficultyType.MEDIUM, medium.difficulty)
        assertEquals(DifficultyType.HARD, hard.difficulty)
    }

    @Test
    fun `should create course with different course types`() = runBlocking {
        // Arrange
        val mentalType = createCourseType(CourseTypes.Mental, "Mental wellness", "#33FF57")
        val physicalType = createCourseType(CourseTypes.Physical, "Physical fitness", "#3357FF")
        val financialType = createCourseType(CourseTypes.Financial, "Money management", "#FF33F5")
        val socialType = createCourseType(CourseTypes.Social, "Social skills", "#F5FF33")
        val creativeType = createCourseType(CourseTypes.Creative, "Creative thinking", "#33FFF5")
        val lifestyleType = createCourseType(CourseTypes.Lifestyle, "Lifestyle improvement", "#FF8333")
        val educationType = createCourseType(CourseTypes.Education, "Learning", "#8333FF")

        // Act
        val mental = repository.create("Mental Course", "Desc", DifficultyType.EASY, mentalType.id.value)
        val physical = repository.create("Physical Course", "Desc", DifficultyType.MEDIUM, physicalType.id.value)
        val financial = repository.create("Financial Course", "Desc", DifficultyType.HARD, financialType.id.value)
        val social = repository.create("Social Course", "Desc", DifficultyType.EASY, socialType.id.value)
        val creative = repository.create("Creative Course", "Desc", DifficultyType.MEDIUM, creativeType.id.value)
        val lifestyle = repository.create("Lifestyle Course", "Desc", DifficultyType.HARD, lifestyleType.id.value)
        val education = repository.create("Education Course", "Desc", DifficultyType.EASY, educationType.id.value)

        // Assert
        assertEquals(CourseTypes.Mental.name, mental.type.name)
        assertEquals(CourseTypes.Physical.name, physical.type.name)
        assertEquals(CourseTypes.Financial.name, financial.type.name)
        assertEquals(CourseTypes.Social.name, social.type.name)
        assertEquals(CourseTypes.Creative.name, creative.type.name)
        assertEquals(CourseTypes.Lifestyle.name, lifestyle.type.name)
        assertEquals(CourseTypes.Education.name, education.type.name)
    }

    @Test
    fun `should create course with all fields`() = runBlocking {
        // Arrange
        val type = createCourseType(CourseTypes.Education, "Learning platform", "#00FF00")

        // Act
        val course = repository.create(
            title = "Complete Kotlin Course",
            description = "Master Kotlin programming from basics to advanced",
            difficulty = DifficultyType.MEDIUM,
            typeId = type.id.value
        )

        // Assert
        assertNotNull(course.id)
        assertEquals("Complete Kotlin Course", course.title)
        assertEquals("Master Kotlin programming from basics to advanced", course.description)
        assertEquals(DifficultyType.MEDIUM.name, course.difficulty.name)
        assertEquals(type.id.value, course.type.id)
        assertEquals(CourseTypes.Education.name, course.type.name)
        assertEquals("Learning platform", course.type.description)
        assertEquals("#00FF00", course.type.color)
        assertEquals(0, course.likeCount)
    }

    @Test
    fun `should get courses by type with all enum variants`() = runBlocking {
        // Arrange
        val mentalType = createCourseType(CourseTypes.Mental)
        val physicalType = createCourseType(CourseTypes.Physical)
        val financialType = createCourseType(CourseTypes.Financial)

        repository.create("Meditation 101", "Learn to meditate", DifficultyType.EASY, mentalType.id.value)
        repository.create("Yoga Basics", "Start your yoga journey", DifficultyType.EASY, physicalType.id.value)
        repository.create("Investment Guide", "Learn investing", DifficultyType.HARD, financialType.id.value)
        repository.create("Mindfulness", "Advanced meditation", DifficultyType.MEDIUM, mentalType.id.value)

        // Act
        val mentalCourses = repository.getByType(mentalType.id.value)

        // Assert
        assertEquals(2, mentalCourses.size)
        assertTrue(mentalCourses.all { it.type.name == CourseTypes.Mental.name })
        assertTrue(mentalCourses.any { it.title == "Meditation 101" })
        assertTrue(mentalCourses.any { it.title == "Mindfulness" })
    }

    @Test
    fun `should delete old courses and preserve courses with users`() = runBlocking {
        // Arrange
        val type = createCourseType()

        // Создаем курсы разных типов сложности
        val courseWithUser = repository.create(
            "Popular Course",
            "Has students",
            DifficultyType.EASY,
            type.id.value
        )

        val courseWithoutUser1 = repository.create(
            "Unpopular Course 1",
            "No students",
            DifficultyType.MEDIUM,
            type.id.value
        )

        val courseWithoutUser2 = repository.create(
            "Unpopular Course 2",
            "No students either",
            DifficultyType.HARD,
            type.id.value
        )

        // Создаем пользователя и привязываем к первому курсу со статусом
        val userId = createUser()

        transaction {
            UserCourseTable.insert {
                it[UserCourseTable.userId] = userId
                it[UserCourseTable.courseId] = courseWithUser.id
                it[status] = CourseStatus.IN_PROGRESS
            }
        }

        // Act
        repository.deleteOldCourses()

        // Assert
        val remainingCourses = repository.getAll()
        assertEquals(1, remainingCourses.size)
        assertEquals(courseWithUser.id, remainingCourses.first().id)
        assertEquals(DifficultyType.EASY, remainingCourses.first().difficulty)

        assertNull(repository.getCourse(courseWithoutUser1.id))
        assertNull(repository.getCourse(courseWithoutUser2.id))
    }

    @Test
    fun `should preserve courses with different user statuses`() = runBlocking {
        // Arrange
        val type = createCourseType()

        val courseNotStarted = repository.create("Not Started", "Desc", DifficultyType.EASY, type.id.value)
        val courseInProgress = repository.create("In Progress", "Desc", DifficultyType.MEDIUM, type.id.value)
        val courseCompleted = repository.create("Completed", "Desc", DifficultyType.HARD, type.id.value)
        val courseNoUsers = repository.create("No Users", "Desc", DifficultyType.EASY, type.id.value)

        val userId = createUser()

        transaction {
            // Пользователь на разных курсах с разными статусами
            UserCourseTable.insert {
                it[UserCourseTable.userId] = userId
                it[UserCourseTable.courseId] = courseNotStarted.id
                it[status] = CourseStatus.NOT_STARTED
            }
            UserCourseTable.insert {
                it[UserCourseTable.userId] = userId
                it[UserCourseTable.courseId] = courseInProgress.id
                it[status] = CourseStatus.IN_PROGRESS
            }
            UserCourseTable.insert {
                it[UserCourseTable.userId] = userId
                it[UserCourseTable.courseId] = courseCompleted.id
                it[status] = CourseStatus.COMPLETED
            }
        }

        // Act
        repository.deleteOldCourses()

        // Assert
        val remainingCourses = repository.getAll()
        assertEquals(3, remainingCourses.size)
        assertTrue(remainingCourses.any { it.id == courseNotStarted.id })
        assertTrue(remainingCourses.any { it.id == courseInProgress.id })
        assertTrue(remainingCourses.any { it.id == courseCompleted.id })
        assertFalse(remainingCourses.any { it.id == courseNoUsers.id })
    }

    @Test
    fun `should throw exception when creating course with non-existent type`(): Unit = runBlocking {
        // Act & Assert
        assertThrows<EntityNotFoundException> {
            runBlocking {
                repository.create(
                    title = "Invalid Course",
                    description = "Description",
                    difficulty = DifficultyType.EASY,
                    typeId = 9999
                )
            }
        }
    }

    @Test
    fun `should increment like count for course`() = runBlocking {
        // Arrange
        val type = createCourseType()
        val course = repository.create(
            title = "Popular Course",
            description = "Will get likes",
            difficulty = DifficultyType.MEDIUM,
            typeId = type.id.value
        )

        assertEquals(0, course.likeCount)

        // Act
        val newLikeCount = repository.likeIncrement(course.id)

        // Assert
        assertEquals(1, newLikeCount)

        val updatedCourse = repository.getCourse(course.id)
        assertEquals(1, updatedCourse!!.likeCount)
    }

    @Test
    fun `should handle course with all difficulty levels in queries`() = runBlocking {
        // Arrange
        val type = createCourseType()

        val easy = repository.create("Easy", "Easy desc", DifficultyType.EASY, type.id.value)
        val medium = repository.create("Medium", "Medium desc", DifficultyType.MEDIUM, type.id.value)
        val hard = repository.create("Hard", "Hard desc", DifficultyType.HARD, type.id.value)

        // Act
        val allCourses = repository.getAll()

        // Assert
        assertEquals(3, allCourses.size)

        val easyCourse = allCourses.find { it.id == easy.id }
        val mediumCourse = allCourses.find { it.id == medium.id }
        val hardCourse = allCourses.find { it.id == hard.id }

        assertEquals(DifficultyType.EASY, easyCourse!!.difficulty)
        assertEquals(DifficultyType.MEDIUM, mediumCourse!!.difficulty)
        assertEquals(DifficultyType.HARD, hardCourse!!.difficulty)
    }

    @Test
    fun `should delete course with specific difficulty`() = runBlocking {
        // Arrange
        val type = createCourseType()
        val easyCourse = repository.create("Easy", "Easy", DifficultyType.EASY, type.id.value)
        val hardCourse = repository.create("Hard", "Hard", DifficultyType.HARD, type.id.value)

        // Act
        val deleted = repository.delete(easyCourse.id)

        // Assert
        assertTrue(deleted)

        val remainingCourses = repository.getAll()
        assertEquals(1, remainingCourses.size)
        assertEquals(hardCourse.id, remainingCourses.first().id)
        assertEquals(DifficultyType.HARD, remainingCourses.first().difficulty)
    }
}