package com.deino.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Ibadah sunnah yang dicatat pada satu hari. [kind] adalah nama enum IbadahKind (Dhuha, Puasa, DzikirPagi). */
@Entity(tableName = "ibadah_log", primaryKeys = ["epochDay", "kind"])
data class IbadahLogEntity(
    val epochDay: Long,
    val kind: String,
    val loggedAtEpochMillis: Long,
)

/** Target ibadah buatan pengguna. [kind] adalah nama enum TargetKind; arti [goal] bergantung pada jenisnya. */
@Entity(tableName = "ibadah_target")
data class IbadahTargetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val goal: Int,
    val startEpochDay: Long,
    val createdAtEpochMillis: Long,
)
