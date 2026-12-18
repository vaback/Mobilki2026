package com.example.userdirectory

class UserRepository(private val userApi: UserApi) {

    suspend fun getUsers(): List<User> {
        return userApi.getUsers()
    }
}