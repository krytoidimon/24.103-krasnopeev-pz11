package com.example.taskmanager

/**
 * Модель задачи.
 * id - уникальный номер, title - название, completed - состояние выполнения.
 */
data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)
