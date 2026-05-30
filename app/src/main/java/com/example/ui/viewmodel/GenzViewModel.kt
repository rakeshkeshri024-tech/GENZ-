package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.database.*
import com.example.data.repository.GenzRepository
import com.example.data.api.GeminiApiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

enum class GenzScreen {
    LOGIN,
    SIGNUP,
    ONBOARDING,
    MAIN_TAB_NAV, // Holds bottom tabs
    CHAT_DETAIL,
    VOICE_ROOM_ACTIVE,
    ISSUE_DETAIL,
    QUESTIONS_HUB,
    LEADERBOARDS,
    ADMIN_PANEL
}

enum class GenzTab {
    HOME,
    EXPLORE,
    CREATE,
    COMMUNITIES,
    NOTIFICATIONS,
    PROFILE
}

class GenzViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application.applicationContext,
            AppDatabase::class.java,
            "genz_database"
        ).fallbackToDestructiveMigration().build()
    }

    val repository: GenzRepository by lazy {
        GenzRepository(database.genzDao())
    }

    // --- Core Navigation States ---
    private val _currentScreen = MutableStateFlow(GenzScreen.LOGIN)
    val currentScreen: StateFlow<GenzScreen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(GenzTab.HOME)
    val currentTab: StateFlow<GenzTab> = _currentTab.asStateFlow()

    // --- Active User Sessions ---
    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.getUserById(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Selected Item States for Detail Screens ---
    private val _selectedPostId = MutableStateFlow<String?>(null)
    val selectedPostId: StateFlow<String?> = _selectedPostId.asStateFlow()

    private val _selectedIssueId = MutableStateFlow<String?>(null)
    val selectedIssueId: StateFlow<String?> = _selectedIssueId.asStateFlow()

    private val _selectedCommunityId = MutableStateFlow<String?>(null)
    val selectedCommunityId: StateFlow<String?> = _selectedCommunityId.asStateFlow()

    private val _chatPartnerId = MutableStateFlow<String?>(null)
    val chatPartnerId: StateFlow<String?> = _chatPartnerId.asStateFlow()
    
    private val _chatPartnerName = MutableStateFlow<String>("")
    val chatPartnerName: StateFlow<String> = _chatPartnerName.asStateFlow()

    private val _chatRoomType = MutableStateFlow<String>("Private") // "Private", "Group", "District"
    val chatRoomType: StateFlow<String> = _chatRoomType.asStateFlow()

    private val _activeVoiceRoomId = MutableStateFlow<String?>(null)
    val activeVoiceRoomId: StateFlow<String?> = _activeVoiceRoomId.asStateFlow()

    // --- Reactive Data Flows ---
    val allPosts: StateFlow<List<PostEntity>> = repository.getAllPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allIssues: StateFlow<List<IssueEntity>> = repository.getAllIssues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCommunities: StateFlow<List<CommunityEntity>> = repository.getAllCommunities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val questionsHubPosts: StateFlow<List<PostEntity>> = repository.getQuestionsHub()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboardUsers: StateFlow<List<UserEntity>> = repository.getAllUsersSortedByImpact()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeVoiceRooms: StateFlow<List<VoiceRoomEntity>> = repository.getAllActiveVoiceRooms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Custom Direct Notifications List ---
    private val _notifications = MutableStateFlow<List<GenzNotification>>(emptyList())
    val notifications: StateFlow<List<GenzNotification>> = _notifications.asStateFlow()

    // --- Loading & Prompt Processing States ---
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiResultText = MutableStateFlow<String?>(null)
    val aiResultText: StateFlow<String?> = _aiResultText.asStateFlow()

    private val _moderationWarning = MutableStateFlow<String?>(null)
    val moderationWarning: StateFlow<String?> = _moderationWarning.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed database with beautiful data to make it immediately pop out!
            repository.seedDatabaseIfEmpty()
            
            // Push some helpful introductory notifications
            _notifications.value = listOf(
                GenzNotification(
                    id = "init_welcome",
                    title = "Welcome to GENZ app!",
                    content = "Participate in local conversations and report civic problems to level up your Impact Score 🚀",
                    category = "System",
                    timestamp = System.currentTimeMillis()
                ),
                GenzNotification(
                    id = "init_gemini",
                    title = "Gemini AI Helper is Ready",
                    content = "Ask the writing assistant, double-check content moderation in real-time, or summarize deep comment threads instantly!",
                    category = "AI Assistant",
                    timestamp = System.currentTimeMillis() - 5000
                )
            )
        }
    }

    // --- Auth & Onboarding Flow ---

    fun login(email: String) {
        viewModelScope.launch {
            val users = repository.getAllUsersSortedByImpact().first()
            val existing = users.find { it.email.equals(email, ignoreCase = true) }
            if (existing != null) {
                // Update login streak and login time
                val currentSec = System.currentTimeMillis()
                val delta = currentSec - existing.lastLoginTimestamp
                val isNewDay = delta > 20 * 3600 * 1000 // approx 20 hours threshold
                val updatedStreak = if (isNewDay) existing.loginStreak + 1 else existing.loginStreak
                
                val updatedUser = existing.copy(
                    lastLoginTimestamp = currentSec,
                    loginStreak = updatedStreak
                )
                repository.insertUser(updatedUser)
                _currentUserId.value = existing.userId
                _currentScreen.value = GenzScreen.MAIN_TAB_NAV
                addNotification("Welcome back, ${existing.name}!", "Your current login streak is ${updatedUser.loginStreak} days. Keep up the civic action!", "Streak Alert")
            } else {
                // Not found, go to Signup
                _currentScreen.value = GenzScreen.SIGNUP
            }
        }
    }

    fun signup(name: String, email: String, username: String) {
        viewModelScope.launch {
            val userId = "user_${UUID.randomUUID().toString().take(6)}"
            val newUser = UserEntity(
                userId = userId,
                name = name,
                username = username,
                email = email,
                photo = "https://images.unsplash.com/photo-1534528741775-53994a69daeb", // Premium placeholder avatar
                state = "Bihar",
                district = "Patna",
                bio = "Newly registered civic leader ready to make a positive impact!",
                createdAt = System.currentTimeMillis()
            )
            repository.insertUser(newUser)
            _currentUserId.value = userId
            _currentScreen.value = GenzScreen.ONBOARDING
        }
    }

    fun completeOnboarding(state: String, district: String, bio: String, interests: List<String>) {
        viewModelScope.launch {
            val u = currentUser.value ?: return@launch
            val updated = u.copy(
                state = state,
                district = district,
                bio = bio,
                // Add first badge!
                badgesJson = "[\"Verified Contributor\"]",
                impactScore = 50, // Welcome bonus points!
                xp = 250,
                level = 1
            )
            repository.insertUser(updated)
            _currentScreen.value = GenzScreen.MAIN_TAB_NAV
            addNotification("Onboarding Completed!", "Welcome to standard GENZ network. You've been awarded 'Verified Contributor' badge!", "Achievement")
        }
    }

    // --- Navigation Helpers ---

    fun navigateTo(screen: GenzScreen) {
        _currentScreen.value = screen
    }

    fun navigateToTab(tab: GenzTab) {
        _currentTab.value = tab
        _currentScreen.value = GenzScreen.MAIN_TAB_NAV
    }

    fun openPostDetails(postId: String) {
        _selectedPostId.value = postId
    }

    fun openIssueDetails(issueId: String) {
        _selectedIssueId.value = issueId
        _currentScreen.value = GenzScreen.ISSUE_DETAIL
    }

    fun openCommunityChat(communityId: String, name: String) {
        _selectedCommunityId.value = communityId
        _chatPartnerId.value = communityId
        _chatPartnerName.value = name
        _chatRoomType.value = "District"
        _currentScreen.value = GenzScreen.CHAT_DETAIL
    }

    fun openPrivateChat(userId: String, name: String) {
        _chatPartnerId.value = userId
        _chatPartnerName.value = name
        _chatRoomType.value = "Private"
        _currentScreen.value = GenzScreen.CHAT_DETAIL
    }

    fun openQuestionsHub() {
        _currentScreen.value = GenzScreen.QUESTIONS_HUB
    }

    fun openLeaderboards() {
        _currentScreen.value = GenzScreen.LEADERBOARDS
    }

    fun openAdminPanel() {
        _currentScreen.value = GenzScreen.ADMIN_PANEL
    }

    // --- Action Handlers ---

    fun likePost(postId: String) {
        viewModelScope.launch {
            val uId = _currentUserId.value ?: return@launch
            val wasLiked = repository.toggleLikePost(postId, uId)
            if (wasLiked) {
                gainXp(10) // Small reward for liking constructive text
                // Also trigger notification simulation if creator is different
                val p = allPosts.value.find { it.postId == postId }
                if (p != null && p.userId != uId) {
                    addNotification("Post Liked", "${currentUser.value?.name ?: "Someone"} liked your post about ${p.category}!", "Engage")
                }
            }
        }
    }

    fun addComment(postId: String, text: String) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            repository.insertComment(
                postId = postId,
                userId = user.userId,
                userName = user.name,
                userPhoto = user.photo,
                text = text
            )
            gainXp(25) // Good reward for constructive comment
            
            // AI automatic response check
            if (text.contains("summary", ignoreCase = true) || text.contains("ai", ignoreCase = true)) {
                addNotification("AI Assistant Active", "Summarizing long discussions is available via the header button!", "AI Help")
            }
        }
    }

    fun votePoll(postId: String, option: String) {
        viewModelScope.launch {
            val uId = _currentUserId.value ?: return@launch
            repository.voteInPoll(postId, uId, option)
            gainXp(15) // Reward for voting on issues
        }
    }

    fun createNewPost(content: String, category: String, isQuestion: Boolean, options: List<String>? = null) {
        viewModelScope.launch {
            val u = currentUser.value ?: return@launch
            
            // Check content moderation BEFORE posting
            _isAiLoading.value = true
            val mod = GeminiApiClient.moderateContent(content)
            _isAiLoading.value = false
            
            if (mod.isFlagged) {
                _moderationWarning.value = "AI Moderation Blocked: ${mod.reason}"
                return@launch
            }
            
            _moderationWarning.value = null
            
            repository.createPost(
                userId = u.userId,
                authorName = u.name,
                authorUsername = u.username,
                authorPhoto = u.photo,
                content = content,
                category = category,
                district = u.district,
                state = u.state,
                pollOptions = options,
                isQuestion = isQuestion
            )
            
            val points = if (isQuestion) 40 else 30
            gainXp(points)
            
            // Reset to Feed Tab
            _currentTab.value = GenzTab.HOME
            _currentScreen.value = GenzScreen.MAIN_TAB_NAV
            addNotification("Post Published Successfully!", "AI moderated and approved your post for ${u.district}.", "Success")
        }
    }

    fun clearModerationWarning() {
        _moderationWarning.value = null
    }

    fun createNewIssue(title: String, description: String, category: String, image: String? = null, lat: Double = 0.0, lng: Double = 0.0) {
        viewModelScope.launch {
            val u = currentUser.value ?: return@launch
            
            // AI moderation check
            _isAiLoading.value = true
            val mod = GeminiApiClient.moderateContent("$title. $description")
            _isAiLoading.value = false
            
            if (mod.isFlagged) {
                _moderationWarning.value = "AI Moderation Blocked Issue: ${mod.reason}"
                return@launch
            }
            
            _moderationWarning.value = null
            
            repository.createIssue(
                title = title,
                description = description,
                category = category,
                image = image ?: "https://images.unsplash.com/photo-1594818856205-502aab3540ce", // Clean placeholder
                district = u.district,
                state = u.state,
                creatorId = u.userId,
                creatorName = u.name,
                lat = lat,
                lng = lng
            )
            
            gainXp(50) // Major reward for reporting local problem
            
            // Back to Explore Tab (where issues reside)
            _currentTab.value = GenzTab.EXPLORE
            _currentScreen.value = GenzScreen.MAIN_TAB_NAV
            addNotification("Municipal Complaint Reported!", "Your issue has been logged for district ${u.district}. Tracking has started.", "Issue Reporter")
        }
    }

    fun supportIssue(issueId: String) {
        viewModelScope.launch {
            val uId = _currentUserId.value ?: return@launch
            repository.toggleSupportIssue(issueId, uId)
            gainXp(10) // Support points
        }
    }

    fun sendChat(message: String) {
        viewModelScope.launch {
            val u = currentUser.value ?: return@launch
            val partnerId = _chatPartnerId.value ?: return@launch
            
            repository.sendChatMessage(
                senderId = u.userId,
                senderName = u.name,
                senderPhoto = u.photo,
                message = message,
                roomType = _chatRoomType.value,
                targetId = partnerId
            )
            
            gainXp(5) // Conversation points
            
            // Simulate AI trigger or typing response in private message if chat partner is sneak/aarav/karan
            if (_chatRoomType.value == "Private" && (partnerId == "user_sneha" || partnerId == "user_aarav" || partnerId == "user_karan")) {
                simulateReply(partnerId, message)
            }
        }
    }

    private fun simulateReply(partnerId: String, text: String) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500) // Beautiful live simulation delay!
            val partners = repository.getAllUsersSortedByImpact().first()
            val partner = partners.find { it.userId == partnerId } ?: return@launch
            
            val responseText = if (text.contains("help", true) || text.contains("how to", true)) {
                "That sounds superb. I suggest using the GENZ AI Writing Assistant in the Create panel to formulate our pitch perfectly!"
            } else if (text.contains("meeting", true) || text.contains("call", true)) {
                "Awesome! Let's schedule a dedicated GENZ Voice Room so everyone in the Delhi/Mumbai/Patna networks can tune in!"
            } else {
                "Thanks for the constructive feedback! Together, we can definitely solve this district concern."
            }

            repository.sendChatMessage(
                senderId = partner.userId,
                senderName = partner.name,
                senderPhoto = partner.photo,
                message = responseText,
                roomType = "Private",
                targetId = currentUser.value?.userId ?: ""
            )
            
            addNotification("New Message", "${partner.name}: $responseText", "Chat")
        }
    }

    // --- Voice Rooms ---

    fun createVoiceRoom(title: String, category: String) {
        viewModelScope.launch {
            val u = currentUser.value ?: return@launch
            val roomId = repository.createVoiceRoom(title, category, u.userId, u.name, u.photo)
            _activeVoiceRoomId.value = roomId
            _currentScreen.value = GenzScreen.VOICE_ROOM_ACTIVE
            gainXp(40)
            addNotification("Audio Room Live!", "You are now hosting: '$title'. Local members can join.", "Voice")
        }
    }

    fun joinVoiceRoom(roomId: String) {
        viewModelScope.launch {
            val uId = _currentUserId.value ?: return@launch
            repository.joinVoiceRoom(roomId, uId)
            _activeVoiceRoomId.value = roomId
            _currentScreen.value = GenzScreen.VOICE_ROOM_ACTIVE
            gainXp(10)
        }
    }

    fun leaveVoiceRoom() {
        viewModelScope.launch {
            val rId = _activeVoiceRoomId.value ?: return@launch
            repository.leaveVoiceRoom(rId)
            _activeVoiceRoomId.value = null
            _currentScreen.value = GenzScreen.MAIN_TAB_NAV
            _currentTab.value = GenzTab.EXPLORE // Back with Voice layout
        }
    }

    // --- Gamification Engine (Constructive XP System) ---

    private suspend fun gainXp(amount: Int) {
        val u = currentUser.value ?: return
        var newXp = u.xp + amount
        var newLevel = u.level
        var xpRequiredForNext = newLevel * 400
        
        while (newXp >= xpRequiredForNext) {
            newXp -= xpRequiredForNext
            newLevel++
            xpRequiredForNext = newLevel * 400
            
            // Trigger beautiful notification!
            addNotification("LEVEL UP! 🎉", "Congratulations! You reached Level $newLevel on GENZ. Your impact score increased!", "Achievement")
        }

        // Calculate impact score dynamically based on level + contributions
        val bonusBadgesScore = when (u.level) {
            1 -> 0
            2 -> 50
            3 -> 100
            else -> 200
        }
        val nextImpactScore = (newLevel - 1) * 100 + (newXp / 5) + bonusBadgesScore

        // Automatically assign badges based on accomplishments
        val currentBadges = u.badgesJson.let { 
            // Manual parse
            it.removeSurrounding("[", "]").split(",").map { it.trim().replace("\"", "") }.filter { it.isNotEmpty() }.toMutableList()
        }

        if (newLevel >= 3 && "Top Contributor" !in currentBadges) {
            currentBadges.add("Top Contributor")
            addNotification("New Badge Earned!", "You've been awarded 'Top Contributor' badge!", "Badge")
        }
        if (allIssues.value.count { it.creatorId == u.userId } >= 1 && "Issue Reporter" !in currentBadges) {
            currentBadges.add("Issue Reporter")
            addNotification("New Badge Earned!", "You've been awarded 'Issue Reporter' badge!", "Badge")
        }

        val updatedUser = u.copy(
            xp = newXp,
            level = newLevel,
            impactScore = nextImpactScore,
            badgesJson = currentBadges.map { "\"$it\"" }.toString()
        )
        repository.insertUser(updatedUser)
    }

    // --- Gemini Interactive API Actions ---

    fun askAiWritingAssistant(points: String, category: String, tone: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiResultText.value = null
            val result = GeminiApiClient.generatePost(points, tone, category)
            _aiResultText.value = result
            _isAiLoading.value = false
        }
    }

    fun askAiDiscussionSummary(postId: String, postContent: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiResultText.value = null
            // Load comments
            val comments = repository.getCommentsForPost(postId).first()
            val commentTexts = comments.map { "${it.userName}: ${it.text}" }
            
            val result = GeminiApiClient.summarizeDiscussion(postContent, commentTexts)
            _aiResultText.value = result
            _isAiLoading.value = false
        }
    }

    fun clearAiResult() {
        _aiResultText.value = null
    }

    // --- Internal Helpers ---

    private fun addNotification(title: String, content: String, category: String) {
        val current = _notifications.value.toMutableList()
        current.add(
            0,
            GenzNotification(
                id = UUID.randomUUID().toString(),
                title = title,
                content = content,
                category = category,
                timestamp = System.currentTimeMillis()
            )
        )
        _notifications.value = current
    }

    private suspend fun addNotification(id: String, title: String, content: String, category: String) {
        val current = _notifications.value.toMutableList()
        current.add(
            0,
            GenzNotification(
                id = id,
                title = title,
                content = content,
                category = category,
                timestamp = System.currentTimeMillis()
            )
        )
        _notifications.value = current
    }

    // --- Admin Dashboard Helpers ---

    fun joinCommunity(communityId: String) {
        viewModelScope.launch {
            val uId = _currentUserId.value ?: return@launch
            repository.joinCommunity(communityId, uId)
            gainXp(15)
            addNotification("Joined Community!", "You connected to community network node: $communityId", "Success")
        }
    }

    fun addReaction(messageId: String, emoji: String) {
        viewModelScope.launch {
            val uId = _currentUserId.value ?: return@launch
            val partnerId = _chatPartnerId.value ?: return@launch
            repository.addReactionToMessage(messageId, uId, emoji, _chatRoomType.value, partnerId)
        }
    }
    
    fun adminDeletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            addNotification("Admin Action Done", "Post ID $postId has been removed by platform moderation panels.", "Moderation")
        }
    }

    fun adminUpdateIssue(issueId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateIssueStatus(issueId, newStatus)
            addNotification("Issue Unified Alert", "Issue status updated to $newStatus.", "Admin")
        }
    }
}

data class GenzNotification(
    val id: String,
    val title: String,
    val content: String,
    val category: String, // "Streak Alert", "Success", "Issue Reporter", "Achievement", "Badge", "System", "Chat"
    val timestamp: Long
)
