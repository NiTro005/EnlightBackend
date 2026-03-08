package domain.service

import domain.model.user.User

interface UserService {
    suspend fun setDefaultUser(): User
}