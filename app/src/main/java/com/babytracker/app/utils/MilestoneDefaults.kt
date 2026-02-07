package com.babytracker.app.utils

import com.babytracker.app.data.db.entities.MilestoneCategory
import com.babytracker.app.data.db.entities.MilestoneRecord

object MilestoneDefaults {

    fun getDefaultMilestones(babyId: Long): List<MilestoneRecord> = listOf(
        // Motor milestones
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Holds head up", expectedAgeMonths = 2, description = "Baby can hold their head steady without support"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Rolls over", expectedAgeMonths = 4, description = "Baby rolls from tummy to back or back to tummy"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Sits without support", expectedAgeMonths = 6, description = "Baby sits up on their own without help"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Crawls", expectedAgeMonths = 9, description = "Baby moves around by crawling"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Pulls to stand", expectedAgeMonths = 10, description = "Baby pulls themselves up to stand using furniture"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "First steps", expectedAgeMonths = 12, description = "Baby takes their first independent steps"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Walks well", expectedAgeMonths = 15, description = "Baby walks steadily on their own"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Runs", expectedAgeMonths = 18, description = "Baby can run, though may be a bit unsteady"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.MOTOR, title = "Kicks a ball", expectedAgeMonths = 24, description = "Child can kick a ball forward"),

        // Social milestones
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SOCIAL, title = "First smile", expectedAgeMonths = 2, description = "Baby's first real social smile"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SOCIAL, title = "Laughs", expectedAgeMonths = 4, description = "Baby laughs out loud"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SOCIAL, title = "Recognizes parents", expectedAgeMonths = 3, description = "Baby clearly recognizes mom and dad"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SOCIAL, title = "Stranger anxiety", expectedAgeMonths = 8, description = "Baby shows discomfort around unfamiliar people"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SOCIAL, title = "Waves bye-bye", expectedAgeMonths = 10, description = "Baby waves goodbye"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SOCIAL, title = "Plays with others", expectedAgeMonths = 24, description = "Child starts playing alongside other children"),

        // Language milestones
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.LANGUAGE, title = "Coos", expectedAgeMonths = 2, description = "Baby makes cooing sounds"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.LANGUAGE, title = "Babbles", expectedAgeMonths = 6, description = "Baby babbles chains of consonants"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.LANGUAGE, title = "Says mama/dada", expectedAgeMonths = 9, description = "Baby says mama or dada with meaning"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.LANGUAGE, title = "First word", expectedAgeMonths = 12, description = "Baby says their first real word"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.LANGUAGE, title = "10+ words", expectedAgeMonths = 18, description = "Child uses at least 10 words"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.LANGUAGE, title = "Two-word phrases", expectedAgeMonths = 24, description = "Child combines two words together"),

        // Cognitive milestones
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.COGNITIVE, title = "Follows objects", expectedAgeMonths = 2, description = "Baby follows moving objects with their eyes"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.COGNITIVE, title = "Reaches for toys", expectedAgeMonths = 4, description = "Baby reaches for and grasps toys"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.COGNITIVE, title = "Object permanence", expectedAgeMonths = 8, description = "Baby looks for hidden objects"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.COGNITIVE, title = "Points to show", expectedAgeMonths = 12, description = "Baby points at things they want or find interesting"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.COGNITIVE, title = "Pretend play", expectedAgeMonths = 18, description = "Child engages in simple pretend play"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.COGNITIVE, title = "Sorts shapes", expectedAgeMonths = 24, description = "Child can sort shapes and colors"),

        // Self-care milestones
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SELF_CARE, title = "Holds bottle", expectedAgeMonths = 6, description = "Baby holds their own bottle"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SELF_CARE, title = "Finger foods", expectedAgeMonths = 8, description = "Baby picks up and eats finger foods"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SELF_CARE, title = "Drinks from cup", expectedAgeMonths = 12, description = "Baby drinks from a sippy cup"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SELF_CARE, title = "Uses spoon", expectedAgeMonths = 15, description = "Baby attempts to use a spoon"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SELF_CARE, title = "Takes off shoes", expectedAgeMonths = 18, description = "Child removes their own shoes"),
        MilestoneRecord(babyId = babyId, category = MilestoneCategory.SELF_CARE, title = "Potty interest", expectedAgeMonths = 24, description = "Child shows interest in potty training")
    )
}
