package com.deino.core.prayer.reminder

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/** Notifikasi lokal iOS; iOS menyimpan maksimal 64, seminggu x 5 sholat masih cukup. */
internal class IosPrayerReminderScheduler : PrayerReminderScheduler {
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun replaceAll(reminders: List<PrayerReminder>) {
        // Deino belum punya notifikasi lokal lain, jadi semua yang tertunda bisa diganti.
        center.removeAllPendingNotificationRequests()
        reminders.forEach { reminder ->
            val at = reminder.at
            val id = "prayer-${at.date}-${reminder.prayer.name}"
            val content = UNMutableNotificationContent().apply {
                setTitle("Waktunya sholat ${reminder.prayer.label}")
                setBody("${at.hour.toString().padStart(2, '0')}:${at.minute.toString().padStart(2, '0')} · ${reminder.locationName}")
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
