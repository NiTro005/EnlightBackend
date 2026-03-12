package application.services.user

import domain.model.user.User
import domain.repository.user.UserRepository
import domain.service.UserService
import java.util.UUID

class UserServiceImpl(private val userRepository: UserRepository): UserService {
    override suspend fun setDefaultUser(): User {
        return userRepository.create(
            name = "user",
            email = generateEmail(),
            password = ""
        )
    }

    private fun generateEmail(): String =
        "defaultUser${UUID.randomUUID()}@anonymous.local"
}