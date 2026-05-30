package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val username: String,
    val email: String,
    val photo: String,
    val state: String,
    val district: String,
    val bio: String,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val impactScore: Int = 0,
    val badgesJson: String = "[]", // List of badge strings
    val xp: Int = 0,
    val level: Int = 1,
    val loginStreak: Int = 1,
    val lastLoginTimestamp: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val postId: String,
    val userId: String,
    val authorName: String,
    val authorUsername: String,
    val authorPhoto: String,
    val content: String,
    val image: String? = null,
    val video: String? = null,
    val category: String, // Jobs, Education, Technology, Governance, Business, Startup, Local Issues, Environment, Healthcare
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val district: String,
    val state: String,
    val likedByUserIdsJson: String = "[]", // JSON List of user IDs who liked
    val pollOptionsJson: String? = null, // JSON List of String options (if poll post)
    val pollVotesJson: String? = null, // JSON Map of Option -> Count
    val votedUserIdsJson: String? = null, // JSON Map of UserID -> SelectedOption
    val isQuestion: Boolean = false,
    val upvotesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val commentId: String,
    val postId: String,
    val userId: String,
    val userName: String,
    val userPhoto: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "communities")
data class CommunityEntity(
    @PrimaryKey val communityId: String,
    val name: String,
    val description: String,
    val district: String,
    val membersCount: Int = 0,
    val joinedUserIdsJson: String = "[]", // JSON List of user IDs who joined
    val rulesJson: String = "[]", // List of rule strings
    val announcementsJson: String = "[]", // JSON array of announcements
    val isOfficial: Boolean = false,
    val ownerId: String = "system",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "issues")
data class IssueEntity(
    @PrimaryKey val issueId: String,
    val title: String,
    val description: String,
    val image: String? = null,
    val district: String,
    val state: String,
    val category: String, // Road, Water, Electricity, School, Hospital, Public complaints
    val status: String = "Reported", // Reported, Investigating, Resolving, Resolved
    val creatorId: String,
    val creatorName: String,
    val supportersJson: String = "[]", // JSON list of userIds who support this issue
    val locationLat: Double = 0.0,
    val locationLng: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chats")
data class ChatMessageEntity(
    @PrimaryKey val messageId: String,
    val senderId: String,
    val senderName: String,
    val senderPhoto: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val roomType: String, // "Private", "Group", "District"
    val targetId: String, // Partner User ID or Community ID or District ID
    val reactionsJson: String = "{}", // Map of UserID -> ReactionEmoji
    val isRead: Boolean = false,
    val isTyping: Boolean = false
)

@Entity(tableName = "voice_rooms")
data class VoiceRoomEntity(
    @PrimaryKey val roomId: String,
    val title: String,
    val category: String, // Jobs, Education, Technology, Business, Current Affairs, Local Issues
    val hostId: String,
    val hostName: String,
    val hostPhoto: String,
    val speakerIdsJson: String = "[]", // User ID list of speakers
    val activeSpeakerId: String? = null,
    val isLive: Boolean = true,
    val membersCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
