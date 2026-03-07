package application.services.user

import domain.model.user.User
import domain.repository.user.UserRepository

class UserService(val userRepository: UserRepository) {
    fun createDefaultUser(): User {
        TODO()
    }
}