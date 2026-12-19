package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        BranchEntity::class,
        StudentEntity::class,
        FeePaymentEntity::class,
        AttendanceEntity::class,
        ActivityPostEntity::class,
        TeacherEntity::class,
        InquiryEntity::class,
        NoticeEntity::class,
        ReminderLogEntity::class,
        CallbackRequestEntity::class,
        DailyCareLogEntity::class,
        ExpenseEntity::class,
        UpiPaymentRequestEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PlaySchoolDatabase : RoomDatabase() {
    abstract fun dao(): PlaySchoolDao

    companion object {
        @Volatile
        private var INSTANCE: PlaySchoolDatabase? = null

        fun getInstance(context: Context): PlaySchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlaySchoolDatabase::class.java,
                    "little_bloom_playschool.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
