package com.deino.core.prayer.reminder

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/** Notifikasi lokal iOS; iOS menyimpan maksimal 64, seminggu x 6 slot masih cukup. */
internal class IosPrayerReminderScheduler : PrayerReminderScheduler {
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun replaceAll(reminders: List<Reminder>) {
        // Deino belum punya notifikasi lokal lain, jadi semua yang tertunda bisa diganti.
        center.removeAllPendingNotificationRequests()
        reminders.forEach { reminder ->
            val at = reminder.at
            val id = "reminder-${at.date}-${reminder.slot}"
            val content = UNMutableNotificationContent().apply {
                setTitle(reminder.title)
                setBody(reminder.body)
                setSound(UNNotificationSound.defaultSound)
            }
            val components = NSDateComponents().apply {
                year = at.year.toLong()
                month = at.month.ordinal.toLong() + 1
                day = at.day.toLong()
                hour = at.hour.toLong()
                minute = at.minute.toLong()
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
            center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(id, content, trigger), null)
        }
    }

    override fun canScheduleExact(): Boolean = true

    override fun openExactAlarmSettings() = Unit
}
