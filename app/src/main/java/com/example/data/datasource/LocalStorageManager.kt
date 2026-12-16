package com.example.data.datasource

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.PasswordHasher
import com.example.data.model.DailyHabit
import com.example.data.model.HabitTimeSlot
import com.example.data.model.Player
import com.example.data.model.FriendshipStatus
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Real Local Data Persistence via Android SharedPreferences.
 * Stores user profile, habits, completed question IDs, streak, XP,
 * gamer tag, bio, and custom friends permanently on the device.
 */
class LocalStorageManager(context: Context) {

  private val prefs: SharedPreferences =
    context.getSharedPreferences("ms_attorney_real_storage", Context.MODE_PRIVATE)

  // ==========================================
  // USER PROFILE & STATS
  // ==========================================

  fun saveUserProfile(profile: UserProfile) {
    prefs.edit()
      .putString("user_id", profile.id)
      .putString("user_display_name", PasswordHasher.sanitizeText(profile.displayName, PasswordHasher.MAX_DISPLAY_NAME_LENGTH))
      .remove("user_email")
      .putString("user_goal", PasswordHasher.sanitizeText(profile.goal, PasswordHasher.MAX_SHORT_TEXT_LENGTH))
      .putInt("user_total_points", profile.totalPoints)
      .putInt("user_level", profile.level)
      .putInt("user_streak_days", profile.streakDays)
      .putInt("user_hearts", profile.hearts)
      .putInt("user_max_hearts", profile.maxHearts)
      .putInt("user_gems", profile.gems)
      .putString("user_current_league", profile.currentLeague)
      .putBoolean("user_is_guest", profile.isGuest)
      .apply()
  }

  fun loadUserProfile(defaultProfile: UserProfile): UserProfile {
    val id = prefs.getString("user_id", defaultProfile.id) ?: defaultProfile.id
    val name = prefs.getString("user_display_name", defaultProfile.displayName) ?: defaultProfile.displayName
    val email = prefs.getString("user_email", defaultProfile.email) ?: defaultProfile.email
    val goal = prefs.getString("user_goal", defaultProfile.goal) ?: defaultProfile.goal
    val points = prefs.getInt("user_total_points", defaultProfile.totalPoints)
    val level = prefs.getInt("user_level", defaultProfile.level)
    val streak = prefs.getInt("user_streak_days", defaultProfile.streakDays)
    val hearts = prefs.getInt("user_hearts", defaultProfile.hearts)
    val maxHearts = prefs.getInt("user_max_hearts", defaultProfile.maxHearts)
    val gems = prefs.getInt("user_gems", defaultProfile.gems)
    val league = prefs.getString("user_current_league", defaultProfile.currentLeague) ?: defaultProfile.currentLeague
    val isGuest = prefs.getBoolean("user_is_guest", defaultProfile.isGuest)

    return defaultProfile.copy(
      id = id,
      displayName = name,
      email = email,
      goal = goal,
      totalPoints = points,
      level = level,
      streakDays = streak,
      hearts = hearts,
      maxHearts = maxHearts,
      gems = gems,
      currentLeague = league,
      isGuest = isGuest,
      isPro = defaultProfile.isPro
    )
  }

  // ==========================================
  // GAMER IDENTITY
  // ==========================================

  fun saveGamerIdentity(gamerTag: String, bio: String, interests: List<String>) {
    prefs.edit()
      .putString("gamer_tag", gamerTag)
      .putString("gamer_bio", bio)
      .putString("gamer_interests", JSONArray(interests).toString())
      .apply()
  }

  fun loadGamerTag(defaultTag: String): String =
    prefs.getString("gamer_tag", defaultTag) ?: defaultTag

  fun loadGamerBio(defaultBio: String): String =
    prefs.getString("gamer_bio", defaultBio) ?: defaultBio

  fun loadGamerInterests(defaultInterests: List<String>): List<String> {
    val raw = prefs.getString("gamer_interests", null) ?: return defaultInterests
    return try {
      val jsonArray = JSONArray(raw)
      val list = mutableListOf<String>()
      for (i in 0 until jsonArray.length()) {
        list.add(jsonArray.getString(i))
      }
      list
    } catch (e: Exception) {
      defaultInterests
    }
  }

  // ==========================================
  // COMPLETED QUESTIONS & STREAK
  // ==========================================

  fun saveCompletedQuestionIds(ids: Set<String>) {
    prefs.edit()
      .putStringSet("completed_question_ids", ids)
      .apply()
  }

  fun loadCompletedQuestionIds(): Set<String> {
    return prefs.getStringSet("completed_question_ids", emptySet()) ?: emptySet()
  }

  // ==========================================
  // HABITS PERSISTENCE
  // ==========================================

  fun saveHabits(habits: List<DailyHabit>) {
    val jsonArray = JSONArray()
    for (habit in habits) {
      val obj = JSONObject().apply {
        put("id", habit.id)
        put("title", habit.title)
        put("desc", habit.description)
        put("slot", habit.timeSlot.name)
        put("completed", habit.isCompleted)
        put("streak", habit.streakDays)
      }
      jsonArray.put(obj)
    }
    prefs.edit().putString("saved_habits", jsonArray.toString()).apply()
  }

  fun loadHabits(defaultHabits: List<DailyHabit>): List<DailyHabit> {
    val raw = prefs.getString("saved_habits", null) ?: return defaultHabits
    return try {
      val jsonArray = JSONArray(raw)
      val list = mutableListOf<DailyHabit>()
      for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)
        val slot = try {
          HabitTimeSlot.valueOf(obj.getString("slot"))
        } catch (e: Exception) {
          HabitTimeSlot.MORNING
        }
        list.add(
          DailyHabit(
            id = obj.getString("id"),
            title = obj.getString("title"),
            description = obj.getString("desc"),
            timeSlot = slot,
            isCompleted = obj.getBoolean("completed"),
            streakDays = obj.getInt("streak")
          )
        )
      }
      if (list.isEmpty()) defaultHabits else list
    } catch (e: Exception) {
      defaultHabits
    }
  }

  // ==========================================
  // CUSTOM ADDED REAL FRIENDS
  // ==========================================

  fun saveCustomFriends(friends: List<Player>) {
    val jsonArray = JSONArray()
    for (f in friends) {
      val obj = JSONObject().apply {
        put("id", f.id)
        put("name", f.username)
        put("tag", f.gamerTag)
        put("avatar", f.avatarEmoji)
        put("bio", f.bio)
        put("level", f.playerLevel)
        put("title", f.playerTitle)
        put("points", f.totalPoints)
        put("streak", f.streakDays)
        put("best", f.highestScore)
        put("status", f.friendshipStatus.name)
        put("online", f.isOnline)
      }
      jsonArray.put(obj)
    }
    prefs.edit().putString("custom_friends", jsonArray.toString()).apply()
  }

  fun loadCustomFriends(defaultFriends: List<Player>): List<Player> {
    val raw = prefs.getString("custom_friends", null) ?: return defaultFriends
    return try {
      val jsonArray = JSONArray(raw)
      val list = mutableListOf<Player>()
      for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)
        val status = try {
          FriendshipStatus.valueOf(obj.getString("status"))
        } catch (e: Exception) {
          FriendshipStatus.FRIENDS
        }
        list.add(
          Player(
            id = obj.getString("id"),
            username = obj.getString("name"),
            gamerTag = obj.getString("tag"),
            avatarEmoji = obj.optString("avatar", "👨‍⚖️"),
            bio = obj.optString("bio", "Fellow advocate and study partner."),
            playerLevel = obj.optInt("level", 1),
            playerTitle = obj.optString("title", "Associate"),
            totalPoints = obj.optInt("points", 120),
            streakDays = obj.optInt("streak", 1),
            highestScore = obj.optInt("best", 75),
            gamesPlayedCount = 10,
            gamingInterests = listOf("Constitutional Law", "BNS 2024"),
            friendshipStatus = status,
            isOnline = obj.optBoolean("online", false)
          )
        )
      }
      if (list.isEmpty()) defaultFriends else list
    } catch (e: Exception) {
      defaultFriends
    }
  }

  // ==========================================
  // LEARNING TRACK PREFERENCES
  // ==========================================

  fun saveShowChambersTrack(show: Boolean) {
    prefs.edit().putBoolean("show_chambers_track", show).apply()
  }

  fun loadShowChambersTrack(): Boolean =
    prefs.getBoolean("show_chambers_track", false)

  fun saveManualShowChambersTrack(show: Boolean) {
    prefs.edit()
      .putBoolean("manual_show_chambers_track", show)
      .putBoolean("show_chambers_track", show)
      .apply()
  }

  fun loadManualShowChambersTrack(): Boolean {
    return if (prefs.contains("manual_show_chambers_track")) {
      prefs.getBoolean("manual_show_chambers_track", false)
    } else {
      false
    }
  }

  fun saveLastSelectedTrack(track: com.example.data.model.PathTrack) {
    prefs.edit().putString("last_selected_track", track.name).apply()
  }

  fun loadLastSelectedTrack(): com.example.data.model.PathTrack? {
    val raw = prefs.getString("last_selected_track", null) ?: return null
    return runCatching { com.example.data.model.PathTrack.valueOf(raw) }.getOrNull()
  }

  // ==========================================
  // RESET ALL DATA (RIGHT TO ERASURE)
  // ==========================================

  fun clearAllData() {
    prefs.edit().clear().apply()
  }
}
