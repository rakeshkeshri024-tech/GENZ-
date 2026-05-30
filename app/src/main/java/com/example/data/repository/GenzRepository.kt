package com.example.data.repository

import com.example.data.database.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class GenzRepository(private val dao: GenzDao) {

    private val moshi = Moshi.Builder().build()
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    // --- User Management ---
    fun getUserById(userId: String): Flow<UserEntity?> = dao.getUserById(userId)
    fun getAllUsersSortedByImpact(): Flow<List<UserEntity>> = dao.getAllUsersSortedByImpact()

    suspend fun insertUser(user: UserEntity) {
        dao.insertUser(user)
    }

    // --- Posts Management ---
    fun getAllPosts(): Flow<List<PostEntity>> = dao.getAllPosts()
    fun getPostsByCategory(category: String): Flow<List<PostEntity>> = dao.getPostsByCategory(category)
    fun getLocalPosts(district: String, state: String): Flow<List<PostEntity>> = dao.getLocalPosts(district, state)
    fun getPostsByUser(userId: String): Flow<List<PostEntity>> = dao.getPostsByUser(userId)
    fun getQuestionsHub(): Flow<List<PostEntity>> = dao.getQuestionsHub()

    suspend fun insertPost(post: PostEntity) {
        dao.insertPost(post)
    }

    suspend fun createPost(
        userId: String,
        authorName: String,
        authorUsername: String,
        authorPhoto: String,
        content: String,
        category: String,
        image: String? = null,
        district: String,
        state: String,
        pollOptions: List<String>? = null,
        isQuestion: Boolean = false
    ) {
        val optionsJson = pollOptions?.let { stringListAdapter.toJson(it) }
        val votesJson = pollOptions?.let { options ->
            val initialVotes = options.associateWith { 0 }
            val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Integer::class.java)
            moshi.adapter<Map<String, Int>>(mapType).toJson(initialVotes)
        }
        val post = PostEntity(
            postId = UUID.randomUUID().toString(),
            userId = userId,
            authorName = authorName,
            authorUsername = authorUsername,
            authorPhoto = authorPhoto,
            content = content,
            category = category,
            image = image,
            district = district,
            state = state,
            pollOptionsJson = optionsJson,
            pollVotesJson = votesJson,
            votedUserIdsJson = "{}",
            isQuestion = isQuestion,
            createdAt = System.currentTimeMillis()
        )
        dao.insertPost(post)
    }

    suspend fun voteInPoll(postId: String, userId: String, option: String) {
        val posts = dao.getAllPosts().first()
        val post = posts.find { it.postId == postId } ?: return

        val optionList = post.pollOptionsJson?.let { stringListAdapter.fromJson(it) } ?: return
        if (option !in optionList) return

        val mapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        val voterMapAdapter = moshi.adapter<Map<String, String>>(mapType)
        val votedUsers = post.votedUserIdsJson?.let { voterMapAdapter.fromJson(it) }?.toMutableMap() ?: mutableMapOf()

        if (votedUsers.containsKey(userId)) return // Already voted

        votedUsers[userId] = option

        val voteMapType = Types.newParameterizedType(Map::class.java, String::class.java, Integer::class.java)
        val voteAdapter = moshi.adapter<Map<String, Int>>(voteMapType)
        val votesMap = post.pollVotesJson?.let { voteAdapter.fromJson(it) }?.toMutableMap() ?: mutableMapOf()

        votesMap[option] = (votesMap[option] ?: 0) + 1

        val updatedPost = post.copy(
            pollVotesJson = voteAdapter.toJson(votesMap),
            votedUserIdsJson = voterMapAdapter.toJson(votedUsers)
        )
        dao.insertPost(updatedPost)
    }

    suspend fun toggleLikePost(postId: String, userId: String): Boolean {
        val posts = dao.getAllPosts().first()
        val post = posts.find { it.postId == postId } ?: return false

        val likedList = post.likedByUserIdsJson.let { stringListAdapter.fromJson(it) }?.toMutableList() ?: mutableListOf()
        val isLiked = likedList.contains(userId)

        if (isLiked) {
            likedList.remove(userId)
        } else {
            likedList.add(userId)
        }

        val updatedPost = post.copy(
            likedByUserIdsJson = stringListAdapter.toJson(likedList),
            likesCount = likedList.size
        )
        dao.insertPost(updatedPost)
        return !isLiked
    }

    suspend fun deletePost(postId: String) {
        dao.deletePost(postId)
    }

    // --- Comments Management ---
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>> = dao.getCommentsForPost(postId)

    suspend fun insertComment(postId: String, userId: String, userName: String, userPhoto: String, text: String) {
        val comment = CommentEntity(
            commentId = UUID.randomUUID().toString(),
            postId = postId,
            userId = userId,
            userName = userName,
            userPhoto = userPhoto,
            text = text,
            createdAt = System.currentTimeMillis()
        )
        dao.insertComment(comment)

        // Increment commentsCount in Post
        val posts = dao.getAllPosts().first()
        val post = posts.find { it.postId == postId }
        if (post != null) {
            dao.insertPost(post.copy(commentsCount = post.commentsCount + 1))
        }
    }

    // --- Communities Management ---
    fun getAllCommunities(): Flow<List<CommunityEntity>> = dao.getAllCommunities()
    fun getLocalCommunities(district: String): Flow<List<CommunityEntity>> = dao.getLocalCommunities(district)
    fun getCommunityById(communityId: String): Flow<CommunityEntity?> = dao.getCommunityById(communityId)

    suspend fun insertCommunity(community: CommunityEntity) {
        dao.insertCommunity(community)
    }

    suspend fun joinCommunity(communityId: String, userId: String) {
        val list = dao.getAllCommunities().first()
        val community = list.find { it.communityId == communityId } ?: return

        val members = community.joinedUserIdsJson.let { stringListAdapter.fromJson(it) }?.toMutableList() ?: mutableListOf()
        if (userId !in members) {
            members.add(userId)
            val updated = community.copy(
                joinedUserIdsJson = stringListAdapter.toJson(members),
                membersCount = members.size
            )
            dao.insertCommunity(updated)
        }
    }

    // --- Issues Management ---
    fun getAllIssues(): Flow<List<IssueEntity>> = dao.getAllIssues()
    fun getLocalIssues(district: String, state: String): Flow<List<IssueEntity>> = dao.getLocalIssues(district, state)

    suspend fun insertIssue(issue: IssueEntity) {
        dao.insertIssue(issue)
    }

    suspend fun createIssue(
        title: String,
        description: String,
        image: String?,
        district: String,
        state: String,
        category: String,
        creatorId: String,
        creatorName: String,
        lat: Double = 0.0,
        lng: Double = 0.0
    ) {
        val issue = IssueEntity(
            issueId = UUID.randomUUID().toString(),
            title = title,
            description = description,
            image = image,
            district = district,
            state = state,
            category = category,
            creatorId = creatorId,
            creatorName = creatorName,
            locationLat = lat,
            locationLng = lng,
            supportersJson = "[\"$creatorId\"]",
            createdAt = System.currentTimeMillis()
        )
        dao.insertIssue(issue)
    }

    suspend fun toggleSupportIssue(issueId: String, userId: String) {
        val issue = dao.getIssueByIdSync(issueId) ?: return
        val supporters = issue.supportersJson.let { stringListAdapter.fromJson(it) }?.toMutableList() ?: mutableListOf()

        if (userId in supporters) {
            supporters.remove(userId)
        } else {
            supporters.add(userId)
        }

        val updated = issue.copy(
            supportersJson = stringListAdapter.toJson(supporters)
        )
        dao.insertIssue(updated)
    }

    suspend fun updateIssueStatus(issueId: String, newStatus: String) {
        val issue = dao.getIssueByIdSync(issueId) ?: return
        val updated = issue.copy(status = newStatus)
        dao.insertIssue(updated)
    }

    // --- Message Management ---
    fun getChatHistory(roomType: String, targetId: String): Flow<List<ChatMessageEntity>> =
        dao.getChatHistory(roomType, targetId)

    suspend fun sendChatMessage(
        senderId: String,
        senderName: String,
        senderPhoto: String,
        message: String,
        roomType: String,
        targetId: String
    ) {
        val chatMsg = ChatMessageEntity(
            messageId = UUID.randomUUID().toString(),
            senderId = senderId,
            senderName = senderName,
            senderPhoto = senderPhoto,
            message = message,
            roomType = roomType,
            targetId = targetId,
            timestamp = System.currentTimeMillis()
        )
        dao.insertChatMessage(chatMsg)
    }

    suspend fun addReactionToMessage(messageId: String, userId: String, emoji: String, roomType: String, targetId: String) {
        val history = dao.getChatHistory(roomType, targetId).first()
        val msg = history.find { it.messageId == messageId } ?: return

        val type = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
        val adapter = moshi.adapter<Map<String, String>>(type)
        val reactions = msg.reactionsJson.let { adapter.fromJson(it) }?.toMutableMap() ?: mutableMapOf()

        reactions[userId] = emoji
        val updated = msg.copy(reactionsJson = adapter.toJson(reactions))
        dao.insertChatMessage(updated)
    }

    // --- Voice Rooms ---
    fun getAllActiveVoiceRooms(): Flow<List<VoiceRoomEntity>> = dao.getAllActiveVoiceRooms()

    suspend fun createVoiceRoom(title: String, category: String, hostId: String, hostName: String, hostPhoto: String): String {
        val roomId = UUID.randomUUID().toString()
        val voiceRoom = VoiceRoomEntity(
            roomId = roomId,
            title = title,
            category = category,
            hostId = hostId,
            hostName = hostName,
            hostPhoto = hostPhoto,
            speakerIdsJson = "[\"$hostId\"]",
            activeSpeakerId = hostId,
            membersCount = 1
        )
        dao.insertVoiceRoom(voiceRoom)
        return roomId
    }

    suspend fun joinVoiceRoom(roomId: String, userId: String) {
        val rooms = dao.getAllActiveVoiceRooms().first()
        val room = rooms.find { it.roomId == roomId } ?: return
        dao.insertVoiceRoom(room.copy(membersCount = room.membersCount + 1))
    }

    suspend fun leaveVoiceRoom(roomId: String) {
        val rooms = dao.getAllActiveVoiceRooms().first()
        val room = rooms.find { it.roomId == roomId } ?: return
        if (room.membersCount <= 1) {
            dao.deleteVoiceRoom(roomId)
        } else {
            dao.insertVoiceRoom(room.copy(membersCount = room.membersCount - 1))
        }
    }

    // --- Seeding Data ---
    suspend fun seedDatabaseIfEmpty() {
        // If users already exist, don't re-seed
        val existingUsers = dao.getAllUsersSortedByImpact().first()
        if (existingUsers.isNotEmpty()) return

        // 1. Seed standard users
        val users = listOf(
            UserEntity(
                userId = "user_aarav",
                name = "Aarav Sharma",
                username = "aarav_sharma",
                email = "aarav@genz.io",
                photo = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                state = "Bihar",
                district = "Patna",
                bio = "Civic tech enthusiast. Hardcore debater interested in youth governance & digital policy.",
                impactScore = 320,
                badgesJson = "[\"Debate Champion\", \"Top Contributor\"]",
                xp = 1600,
                level = 4,
                loginStreak = 5
            ),
            UserEntity(
                userId = "user_sneha",
                name = "Sneha Iyer",
                username = "sneha_iyer",
                email = "sneha@genz.io",
                photo = "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
                state = "Maharashtra",
                district = "Mumbai",
                bio = "Climate activist and startup builder. Let's make cities plastic free. Educating kids weekly.",
                impactScore = 480,
                badgesJson = "[\"Community Helper\", \"Verified Contributor\"]",
                xp = 2400,
                level = 6,
                loginStreak = 12
            ),
            UserEntity(
                userId = "user_karan",
                name = "Karan Malhotra",
                username = "karan_m",
                email = "karan@genz.io",
                photo = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
                state = "Delhi",
                district = "Delhi",
                bio = "Tech builder, coding educator, startup legal guy. Finding technology answers for rural schooling.",
                impactScore = 210,
                badgesJson = "[\"Issue Reporter\"]",
                xp = 1050,
                level = 3,
                loginStreak = 3
            ),
            UserEntity(
                userId = "user_ananya",
                name = "Ananya Reddy",
                username = "ananya_reddy",
                email = "ananya@genz.io",
                photo = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80",
                state = "Karnataka",
                district = "Bengaluru",
                bio = "UI Designer. Passionate about hospital system accessibility and modern public layout designs.",
                impactScore = 150,
                badgesJson = "[\"Community Helper\"]",
                xp = 750,
                level = 2,
                loginStreak = 1
            )
        )

        for (u in users) {
            dao.insertUser(u)
        }

        // 2. Seed Communities
        val communities = listOf(
            CommunityEntity(
                communityId = "comm_patna",
                name = "Patna Youth Network",
                description = "Discussion on municipal work, startup nodes, education system in Bihar, and street-level civic issues solved jointly.",
                district = "Patna",
                membersCount = 1420,
                joinedUserIdsJson = "[\"user_aarav\"]",
                rulesJson = "[\"Be respectful to all participants\", \"Focus on civic improvement, no politically aligned campaigning\", \"Provide evidence for local issue reports\"]",
                announcementsJson = "[\"Next Local Cleanliness Drive at Gandhi Maidan is on Sunday! Join us.\", \"AI analysis of water complaints in Kankarbagh submitted to mayor!\"]",
                isOfficial = true
            ),
            CommunityEntity(
                communityId = "comm_mumbai",
                name = "Mumbai Civic Circle",
                description = "Eco clubs, local transport improvements, solid waste management projects run by students.",
                district = "Mumbai",
                membersCount = 2850,
                joinedUserIdsJson = "[\"user_sneha\"]",
                rulesJson = "[\"Focus on constructive local action\", \"Strictly no hate speech or spamming\", \"Verify facts before reporting general problems\"]",
                announcementsJson = "[\"Plastic collection drive this Saturday in Juhu!\", \"We reached 2000 active civic reporters in Mumbai!\"]",
                isOfficial = true
            ),
            CommunityEntity(
                communityId = "comm_delhi",
                name = "Delhi Scholars Union",
                description = "Education resources sharing, scholarship tips, tech workshops, air pollution policies roundtables.",
                district = "Delhi",
                membersCount = 3110,
                joinedUserIdsJson = "[\"user_karan\"]",
                rulesJson = "[\"Post academic & career opportunities only\", \"Polite debates on transport & pollution policy\", \"Promote sustainable solutions\"]",
                announcementsJson = "[\"Free Coding and Tech classes starting at Rajendra Nagar library!\", \"Air quality suggestions deck compiled by AI ready for distribution.\"]",
                isOfficial = true
            )
        )

        for (c in communities) {
            dao.insertCommunity(c)
        }

        // 3. Seed Posts
        val posts = listOf(
            PostEntity(
                postId = "post_1",
                userId = "user_sneha",
                authorName = "Sneha Iyer",
                authorUsername = "sneha_iyer",
                authorPhoto = "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
                content = "Just launched our sustainable startup project 'GreenBins' in Mumbai! We are distributing biodegradable dry-waste bags across 30 apartment complexes. Youth power can solve composting challenges without waiting for councils. Who is interested to volunteer?",
                category = "Startup",
                likesCount = 42,
                commentsCount = 2,
                sharesCount = 12,
                district = "Mumbai",
                state = "Maharashtra",
                likedByUserIdsJson = "[\"user_aarav\", \"user_karan\"]",
                createdAt = System.currentTimeMillis() - 14400000 // 4 hours ago
            ),
            PostEntity(
                postId = "post_2",
                userId = "user_aarav",
                authorName = "Aarav Sharma",
                authorUsername = "aarav_sharma",
                authorPhoto = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                content = "Should we request Patna municipal corporation to create dedicated bicycle lanes alongside Bailey Road to encourage eco-friendly travel and reduce gridlock? Speed and safety of students is a massive concern.",
                category = "Local Issues",
                likesCount = 29,
                commentsCount = 3,
                sharesCount = 4,
                district = "Patna",
                state = "Bihar",
                likedByUserIdsJson = "[\"user_sneha\"]",
                pollOptionsJson = "[\"Yes, essential\", \"No, Bailey road is too narrow\", \"Instead, expand metro connectivity\"]",
                pollVotesJson = "{\"Yes, essential\": 120, \"No, Bailey road is too narrow\": 31, \"Instead, expand metro connectivity\": 65}",
                votedUserIdsJson = "{\"user_sneha\": \"Yes, essential\"}",
                createdAt = System.currentTimeMillis() - 28800000 // 8 hours ago
            ),
            PostEntity(
                postId = "post_3",
                userId = "user_karan",
                authorName = "Karan Malhotra",
                authorUsername = "karan_m",
                authorPhoto = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
                content = "Educators from NIT/IIT! We are creating an open-source syllabus for high-school students to learn Python, Web Engineering, and AI fundamentals absolutely free of cost. Check details if you want to contribute modules.",
                category = "Education",
                likesCount = 18,
                commentsCount = 1,
                sharesCount = 2,
                district = "Delhi",
                state = "Delhi",
                likedByUserIdsJson = "[]",
                createdAt = System.currentTimeMillis() - 43200000 // 12 hours ago
            ),
            PostEntity(
                postId = "post_q1",
                userId = "user_ananya",
                authorName = "Ananya Reddy",
                authorUsername = "ananya_reddy",
                authorPhoto = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80",
                content = "What are the core skillsets required for young tech enthusiasts to enter public sector product management roles in 2026? Are internships available with state digital divisions?",
                category = "Jobs",
                likesCount = 12,
                commentsCount = 1,
                sharesCount = 1,
                district = "Bengaluru",
                state = "Karnataka",
                isQuestion = true,
                upvotesCount = 15,
                createdAt = System.currentTimeMillis() - 86400000 // 1 day ago
            )
        )

        for (p in posts) {
            dao.insertPost(p)
        }

        // 4. Seed Comments
        val comments = listOf(
            CommentEntity(
                commentId = "comm_c1",
                postId = "post_1",
                userId = "user_aarav",
                userName = "Aarav Sharma",
                userPhoto = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                text = "Absolutely brilliant initiative, Sneha! I would love to adapt this 'GreenBins' workflow for Patna too. We have similar organic composting issues here.",
                createdAt = System.currentTimeMillis() - 10800000
            ),
            CommentEntity(
                commentId = "comm_c2",
                postId = "post_1",
                userId = "user_karan",
                userName = "Karan Malhotra",
                userPhoto = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
                text = "I can help you build a React PWA app in a few hours if you want residents to track garbage collections easily!",
                createdAt = System.currentTimeMillis() - 7200000
            ),
            CommentEntity(
                commentId = "comm_c3",
                postId = "post_2",
                userId = "user_sneha",
                userName = "Sneha Iyer",
                userPhoto = "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
                text = "Bailey road cycling tracks would completely transform daily commutes! I'm voting Yes.",
                createdAt = System.currentTimeMillis() - 25200000
            ),
            CommentEntity(
                commentId = "comment_a1",
                postId = "post_q1",
                userId = "user_karan",
                userName = "Karan Malhotra",
                userPhoto = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
                text = "State tech wings (like NIC, Karnataka Digital Corporation) frequently recruit associate technology consultants. Keep an eye out for open civic engineering listings!",
                createdAt = System.currentTimeMillis() - 50400000
            )
        )

        for (co in comments) {
            dao.insertComment(co)
        }

        // 5. Seed Issues
        val issues = listOf(
            IssueEntity(
                issueId = "issue_1",
                title = "Damaged asphalt block and heavy potholes outside Patna Central School",
                description = "Major road degradation. Dozens of students on bicycles fall down everyday during morning hours. Visually documented below. Needs urgent filing of citizen complaints and repair works from PMC.",
                image = "https://images.unsplash.com/photo-1515162305285-0293e4767cc2", // Pothole placeholder
                district = "Patna",
                state = "Bihar",
                category = "Road problems",
                status = "Investigating",
                creatorId = "user_aarav",
                creatorName = "Aarav Sharma",
                supportersJson = "[\"user_aarav\", \"user_sneha\", \"user_karan\"]",
                locationLat = 25.5941,
                locationLng = 85.1376,
                createdAt = System.currentTimeMillis() - 36 * 3600 * 1000 // 36 hours ago
            ),
            IssueEntity(
                issueId = "issue_2",
                title = "Regular garbage dumping on public pavement block outside Powai Park entrance",
                description = "Open space garbage dump causing horrible visual decay and toxic odors for children entering the park. Needs citizen cleanup vigil and systematic bins deployment.",
                image = "https://images.unsplash.com/photo-1611284446314-60a58ac0deb9", // Garbage placeholder
                district = "Mumbai",
                state = "Maharashtra",
                category = "Water problems", // Used as general civic decay category
                status = "Reported",
                creatorId = "user_sneha",
                creatorName = "Sneha Iyer",
                supportersJson = "[\"user_sneha\", \"user_karan\"]",
                locationLat = 19.1176,
                locationLng = 72.9060,
                createdAt = System.currentTimeMillis() - 12 * 3600 * 1000 // 12 hours ago
            )
        )

        for (i in issues) {
            dao.insertIssue(i)
        }

        // 6. Seed Chats
        val chats = listOf(
            ChatMessageEntity(
                messageId = "chat_m1",
                senderId = "user_aarav",
                senderName = "Aarav Sharma",
                senderPhoto = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                message = "Hey Sneha! Your composting system is absolute gold. Are we organizing a national call this Sunday?",
                timestamp = System.currentTimeMillis() - 3600000,
                roomType = "Private",
                targetId = "user_sneha"
            ),
            ChatMessageEntity(
                messageId = "chat_m2",
                senderId = "user_sneha",
                senderName = "Sneha Iyer",
                senderPhoto = "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
                message = "Yes Aarav! Karan Malhotra from Delhi is also joining. We can pitch it on the GENZ Voice Rooms!",
                timestamp = System.currentTimeMillis() - 1800000,
                roomType = "Private",
                targetId = "user_aarav"
            ),
            ChatMessageEntity(
                messageId = "community_chat_1",
                senderId = "user_aarav",
                senderName = "Aarav Sharma",
                senderPhoto = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                message = "Welcome everyone to Patna Youth Network! Post any local issues or tech startup project ideas you are building here.",
                timestamp = System.currentTimeMillis() - 7200000,
                roomType = "District",
                targetId = "comm_patna"
            )
        )

        for (ch in chats) {
            dao.insertChatMessage(ch)
        }

        // 7. Seed Voice Rooms
        val voiceRooms = listOf(
            VoiceRoomEntity(
                roomId = "room_1",
                title = "Youth Entrepreneurship & Incubators in India",
                category = "Business",
                hostId = "user_sneha",
                hostName = "Sneha Iyer",
                hostPhoto = "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
                speakerIdsJson = "[\"user_sneha\", \"user_aarav\"]",
                activeSpeakerId = "user_sneha",
                membersCount = 42
            ),
            VoiceRoomEntity(
                roomId = "room_2",
                title = "BAILEY ROAD ACTION - Local Traffic Reforms Discussion",
                category = "Local Issues",
                hostId = "user_aarav",
                hostName = "Aarav Sharma",
                hostPhoto = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                speakerIdsJson = "[\"user_aarav\"]",
                activeSpeakerId = "user_aarav",
                membersCount = 18
            )
        )

        for (v in voiceRooms) {
            dao.insertVoiceRoom(v)
        }
    }
}
