package com.example.data

import kotlinx.coroutines.flow.Flow

class ProfileRepository(private val profileDao: ProfileDao) {
    val allProfiles: Flow<List<UserProfile>> = profileDao.getAllProfiles()

    fun getProfile(id: Int): Flow<UserProfile?> {
        return profileDao.getProfileById(id)
    }

    suspend fun insert(profile: UserProfile): Long {
        return profileDao.insertProfile(profile)
    }

    suspend fun update(profile: UserProfile) {
        profileDao.updateProfile(profile)
    }

    suspend fun delete(id: Int) {
        profileDao.deleteProfileById(id)
    }
}
