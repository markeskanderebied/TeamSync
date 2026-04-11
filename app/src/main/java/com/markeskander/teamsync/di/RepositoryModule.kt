package com.markeskander.teamsync.di

import com.markeskander.teamsync.data.remote.repositories.AuthRepositoryImpl
import com.markeskander.teamsync.data.repositories.UserRepositoryImpl
import com.markeskander.teamsync.data.repositories.WorkspaceRepositoryImpl
import com.markeskander.teamsync.domain.repositories.AuthRepository
import com.markeskander.teamsync.domain.repositories.ProjectRepository
import com.markeskander.teamsync.data.repositories.ProjectRepositoryImpl
import com.markeskander.teamsync.data.repositories.TaskRepositoryImpl
import com.markeskander.teamsync.domain.repositories.TaskRepository
import com.markeskander.teamsync.domain.repositories.UserRepository
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindWorkspaceRepository(
        workspaceRepositoryImpl: WorkspaceRepositoryImpl
    ): WorkspaceRepository

    @Binds
    @Singleton
    abstract fun bindProjectRepository(
        impl: ProjectRepositoryImpl
    ): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository
}