package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GenzDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserByIdSync(userId: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY impactScore DESC")
    fun getAllUsersSortedByImpact(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // --- Posts ---
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE category = :category ORDER BY createdAt DESC")
    fun getPostsByCategory(category: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE (district = :district OR state = :state) ORDER BY createdAt DESC")
    fun getLocalPosts(district: String, state: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE userId = :userId ORDER BY createdAt DESC")
    fun getPostsByUser(userId: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isQuestion = 1 ORDER BY upvotesCount DESC, createdAt DESC")
    fun getQuestionsHub(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Query("DELETE FROM posts WHERE postId = :postId")
    suspend fun deletePost(postId: String)

    // --- Comments ---
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt ASC")
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    // --- Communities ---
    @Query("SELECT * FROM communities ORDER BY membersCount DESC")
    fun getAllCommunities(): Flow<List<CommunityEntity>>

    @Query("SELECT * FROM communities WHERE district = :district ORDER BY membersCount DESC")
    fun getLocalCommunities(district: String): Flow<List<CommunityEntity>>

    @Query("SELECT * FROM communities WHERE communityId = :communityId LIMIT 1")
    fun getCommunityById(communityId: String): Flow<CommunityEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunity(community: CommunityEntity)

    // --- Issues ---
    @Query("SELECT * FROM issues ORDER BY createdAt DESC")
    fun getAllIssues(): Flow<List<IssueEntity>>

    @Query("SELECT * FROM issues WHERE (district = :district OR state = :state) ORDER BY createdAt DESC")
    fun getLocalIssues(district: String, state: String): Flow<List<IssueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: IssueEntity)

    @Query("SELECT * FROM issues WHERE issueId = :issueId LIMIT 1")
    suspend fun getIssueByIdSync(issueId: String): IssueEntity?

    // --- Chats ---
    @Query("SELECT * FROM chats WHERE roomType = :roomType AND targetId = :targetId ORDER BY timestamp ASC")
    fun getChatHistory(roomType: String, targetId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chats WHERE messageId = :messageId")
    suspend fun deleteChatMessage(messageId: String)

    // --- Voice Rooms ---
    @Query("SELECT * FROM voice_rooms WHERE isLive = 1 ORDER BY createdAt DESC")
    fun getAllActiveVoiceRooms(): Flow<List<VoiceRoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoiceRoom(room: VoiceRoomEntity)

    @Query("DELETE FROM voice_rooms WHERE roomId = :roomId")
    suspend fun deleteVoiceRoom(roomId: String)
}
