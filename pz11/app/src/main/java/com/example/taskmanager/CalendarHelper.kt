package com.example.taskmanager

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast

/**
 * Открывает приложение "Календарь" с заполненной формой нового события.
 * Разрешения не нужны: пользователь сам подтверждает сохранение записи в календаре.
 */
fun addTaskToCalendar(context: Context, task: Task) {
    val start = System.currentTimeMillis() + 60 * 60 * 1000L // через час
    val end = start + 60 * 60 * 1000L

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, task.title)
        putExtra(CalendarContract.Events.DESCRIPTION, "Задача из приложения «Мои задачи»")
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "На устройстве не найдено приложение «Календарь»",
            Toast.LENGTH_LONG
        ).show()
    }
}
