package com.example.routineofsewa.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class SewaRepository {

    // Current mock user
    private val _currentUser = MutableStateFlow<UserProfile>(
        UserProfile(
            id = "USR-201",
            name = "Sujan Pradhan",
            email = "sujan@sewa.org",
            phone = "+977-9841234567",
            area = "Sunsari,Dharan17",
            role = "user",
            impactPoints = 180
        )
    )
    val currentUser: StateFlow<UserProfile> = _currentUser.asStateFlow()

    // Reports State
    private val _reports = MutableStateFlow<List<ProblemReport>>(initialReports())
    val reports: StateFlow<List<ProblemReport>> = _reports.asStateFlow()

    // Blogs State
    private val _blogs = MutableStateFlow<List<BlogPost>>(initialBlogs())
    val blogs: StateFlow<List<BlogPost>> = _blogs.asStateFlow()

    // Volunteer Activities State
    private val _activities = MutableStateFlow<List<VolunteerActivity>>(initialActivities())
    val activities: StateFlow<List<VolunteerActivity>> = _activities.asStateFlow()

    // Causes Goals State
    private val _causes = MutableStateFlow<List<CauseGoal>>(initialCauses())
    val causes: StateFlow<List<CauseGoal>> = _causes.asStateFlow()

    // --- Action Methods ---

    fun loginDemoUser(role: String) {
        val (name, email) = when (role) {
            "admin" -> "Admin Overseer" to "admin@sewa.org"
            "volunteer" -> "Sewa Volunteer Hero" to "vol@sewa.org"
            else -> "Sujan Pradhan" to "sujan@sewa.org"
        }
        _currentUser.value = UserProfile(
            id = "USR-${Random.nextInt(100, 999)}",
            name = name,
            email = email,
            phone = "+977-9841234567",
            area = "Sunsari,Dharan17",
            role = role,
            impactPoints = if (role == "admin") 500 else if (role == "volunteer") 320 else 180
        )
    }

    fun logout() {
        _currentUser.value = UserProfile("", "", "", "", "", "guest", 0)
    }

    fun updateProfile(name: String, email: String, phone: String, area: String) {
        val current = _currentUser.value
        _currentUser.value = current.copy(
            name = name,
            email = email,
            phone = phone,
            area = area
        )
    }

    fun addReport(title: String, description: String, category: String, location: String, reporter: String): ProblemReport {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        val newReport = ProblemReport(
            id = "REP-${Random.nextInt(106, 999)}",
            title = title,
            description = description,
            category = category,
            location = location,
            status = "pending",
            createdAt = dateFormat.format(Date()),
            upvotes = 0,
            upvotedBy = mutableListOf(),
            reporterName = reporter,
            updates = mutableListOf()
        )
        val currentList = _reports.value.toMutableList()
        currentList.add(0, newReport)
        _reports.value = currentList
        
        // Increase user impact points slightly for contributing
        val user = _currentUser.value
        _currentUser.value = user.copy(impactPoints = user.impactPoints + 30)

        return newReport
    }

    fun toggleUpvoteReport(reportId: String): Boolean {
        val user = _currentUser.value
        if (user.id.isEmpty()) return false

        val currentList = _reports.value.map { report ->
            if (report.id == reportId) {
                val upvoted = report.upvotedBy.contains(user.id)
                val newUpvotedBy = report.upvotedBy.toMutableList()
                val newUpvotes = if (upvoted) {
                    newUpvotedBy.remove(user.id)
                    (report.upvotes - 1).coerceAtLeast(0)
                } else {
                    newUpvotedBy.add(user.id)
                    report.upvotes + 1
                }
                report.copy(
                    upvotes = newUpvotes,
                    upvotedBy = newUpvotedBy
                )
            } else {
                report
            }
        }
        _reports.value = currentList
        return true
    }

    fun addReportUpdate(reportId: String, message: String, newStatus: String? = null) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val currentList = _reports.value.map { report ->
            if (report.id == reportId) {
                val newUpdates = report.updates.toMutableList()
                newUpdates.add(ReportUpdate(date = dateFormat.format(Date()), message = message))
                report.copy(
                    status = newStatus ?: report.status,
                    updates = newUpdates
                )
            } else {
                report
            }
        }
        _reports.value = currentList
    }

    fun joinActivity(activityId: String): Boolean {
        val user = _currentUser.value
        if (user.id.isEmpty()) return false

        val currentList = _activities.value.map { act ->
            if (act.id == activityId) {
                if (act.isUserJoined) {
                    act.copy(
                        volunteersJoined = (act.volunteersJoined - 1).coerceAtLeast(0),
                        isUserJoined = false
                    )
                } else {
                    act.copy(
                        volunteersJoined = act.volunteersJoined + 1,
                        isUserJoined = true
                    )
                }
            } else {
                act
            }
        }
        _activities.value = currentList

        // Adjust impact points
        val isNowJoined = currentList.find { it.id == activityId }?.isUserJoined == true
        val pointsDelta = if (isNowJoined) 50 else -50
        _currentUser.value = user.copy(impactPoints = user.impactPoints + pointsDelta)

        return true
    }

    fun donateToCause(causeName: String, amount: Double): Boolean {
        if (amount <= 0) return false

        val currentList = _causes.value.map { cause ->
            if (cause.name == causeName) {
                // Parse current raised amount like "Rs. 7.2L" to double or similar and add
                // Simple parsing helper
                val cleanRaisedStr = cause.raised.replace("Rs. ", "").replace("L", "")
                val raisedVal = cleanRaisedStr.toDoubleOrNull() ?: 0.0
                val addedVal = amount / 100000.0 // Converting RS to Lakhs
                val newRaisedStr = String.format(Locale.US, "Rs. %.2fL", raisedVal + addedVal)
                
                val cleanTargetStr = cause.target.replace("Rs. ", "").replace("L", "")
                val targetVal = cleanTargetStr.toDoubleOrNull() ?: 1.0
                val newPct = (((raisedVal + addedVal) / targetVal) * 100).toInt().coerceIn(0, 100)

                cause.copy(
                    raised = newRaisedStr,
                    pct = newPct
                )
            } else {
                cause
            }
        }
        _causes.value = currentList

        // Sponsoring gives impact points
        val user = _currentUser.value
        _currentUser.value = user.copy(impactPoints = user.impactPoints + (amount / 10).toInt())

        return true
    }

    // --- Private Initializers ---

    private fun initialReports(): List<ProblemReport> = listOf(
        ProblemReport(
            id = "REP-102",
            title = "Broken Water Pipe in Baneshwor",
            description = "A major underground water pipe has burst near the main junction. Fresh water has been leaking continuously for 24 hours, flooding the local street and causing severe low-pressure water supply in the neighboring houses.",
            category = "Water Supply",
            location = "Sunsari,Dharan17",
            status = "in-progress",
            createdAt = "2026-05-20T10:30:00Z",
            upvotes = 42,
            reporterName = "Ramesh Thapa",
            updates = mutableListOf(
                ReportUpdate("2026-05-20 12:00", "Report received and assigned to water supply department."),
                ReportUpdate("2026-05-21 08:30", "Repair team dispatched. Valve closed to control leakage. Pipe replacement initiated.")
            )
        ),
        ProblemReport(
            id = "REP-103",
            title = "Dangerous Pothole near Patan Hospital",
            description = "Large deep pothole right in the middle of the road. It gets filled with water when it rains, making it virtually invisible. Multiple motorcyclists have crashed here over the past week.",
            category = "Road Infrastructure",
            location = "Lagankhel Road, Lalitpur",
            status = "pending",
            createdAt = "2026-05-22T04:15:00Z",
            upvotes = 89,
            reporterName = "Shruti Shrestha",
            updates = mutableListOf()
        ),
        ProblemReport(
            id = "REP-104",
            title = "Streetlight Malfunction on Chabahil St",
            description = "Entire series of 5 streetlights are completely dead, plunging the street into pitch black after sunset. Highly unsafe for pedestrians returning late from work.",
            category = "Electricity & Lights",
            location = "Chabahil Near Ring Road, Kathmandu",
            status = "investigating",
            createdAt = "2026-05-21T18:00:00Z",
            upvotes = 24,
            reporterName = "Niranjan Giri",
            updates = mutableListOf(
                ReportUpdate("2026-05-22 09:00", "Assigned local engineer for inspecting the circuit line.")
            )
        ),
        ProblemReport(
            id = "REP-105",
            title = "Garbage Pile Up in Kamalpokhari Park",
            description = "Huge piles of organic waste and plastic packaging have accumulated inside the local park area. Stray animals are scattering the waste, and it's emitting a foul smell.",
            category = "Waste Management",
            location = "Kamalpokhari Park Entrance, Kathmandu",
            status = "resolved",
            createdAt = "2026-05-18T06:00:00Z",
            upvotes = 15,
            reporterName = "Aarav Joshi",
            updates = mutableListOf(
                ReportUpdate("2026-05-18 10:00", "Garbage collection scheduled."),
                ReportUpdate("2026-05-19 14:30", "Waste removed and park area completely sanitized. Report closed.")
            )
        )
    )

    private fun initialBlogs(): List<BlogPost> = listOf(
        BlogPost(
            id = "blog-1",
            title = "Sewa Clean-Up Drive: Restoring Kamalpokhari Park",
            excerpt = "Over 50 local volunteers gathered last Saturday to clear plastic waste, plant native trees, and restore the glory of the local pond park.",
            content = "Kamalpokhari Park, once a pristine community gathering spot, has faced heavy littering and neglect. In our recent Clean-Up Drive under the 'Routine of Sewa' initiative, we aimed to address this issue directly.\n\nLed by our dedicated core volunteers and supported by the local municipality, the event kicked off at 7:00 AM on Saturday. We split into three teams:\n\n1. Waste Collection Team: Collected over 120 kg of non-biodegradable waste, separating plastics and glass bottles.\n2. Beautification & Tree Planting Team: Planted 25 native saplings along the pathway and set up organic compost bins.\n3. Awareness Team: Distributed informative flyers to park visitors, explaining the long-term impact of plastic usage.\n\nBy noon, the transformation was clear. The pathways were pristine, trash cans were emptied, and there was a renewed sense of pride in the community. Local business owners even stepped forward to sponsor monthly maintenance packages! We want to thank every single volunteer who dedicated their weekend morning to making this event a massive success.",
            category = "Event Highlight",
            author = "Aditya Shrestha",
            readTime = "4 min read",
            publishedAt = "2026-05-19T10:00:00Z",
            coverImage = "https://images.unsplash.com/photo-1595275313093-f112e07537f1?q=80&w=800&auto=format&fit=crop"
        ),
        BlogPost(
            id = "blog-2",
            title = "Introducing digital issue tracking & verification",
            excerpt = "Discover how our new digital report tracking module empowers every citizen to flag municipal and infrastructural issues with zero red tape.",
            content = "For a long time, lodging complaints meant standing in endless lines or watching paperwork pile up with zero status updates. Routine of Sewa is proud to announce our brand new digital Report & Track Problem module.\n\nStarting today, any resident can use the 'Report a Problem' tab to flag local infrastructural issues. Here is how it works:\n\n1. Pin & Snap: Input the exact location and category of the issue (e.g., broken streetlights, road potholes, water leaks).\n2. Citizen Upvotes: Other neighbors who experience the same issue can 'upvote' the ticket, pushing it to higher priority.\n3. Official Action & Live Tracking: Once confirmed, our volunteers work with municipal bodies to assign field teams. Every step, from 'investigating' to 'in-progress' and 'resolved', is logged and updated on your tracker.\n\nThis puts the power of community monitoring in your hands. Together, we can turn complaints into collective action.",
            category = "Announcement",
            author = "Routine of Sewa Tech Team",
            readTime = "3 min read",
            publishedAt = "2026-05-22T08:00:00Z",
            coverImage = "https://images.unsplash.com/photo-1531297484001-80022131f5a1?q=80&w=800&auto=format&fit=crop"
        ),
        BlogPost(
            id = "blog-3",
            title = "Volunteer Spotlight: Maya Devi feeds 200+ street animals",
            excerpt = "Meet Maya Devi, a full-time school teacher who dedicates every single evening to cooking and distributing food for neglected street dogs in Patan.",
            content = "Every evening at 6:00 PM, residents in Patan can hear a familiar whistle. Within seconds, dozen of stray dogs emerge from dark alleys, tails wagging in excitement. Behind the whistle is Maya Devi, this week's Sewa Spotlight champion.\n\nMaya started her animal feeding routine four years ago during a cold winter. She noticed that the strays in her lane were starving due to restaurant closures. What started with three dogs has now expanded to a massive operation covering 200+ street dogs and cats across Lalitpur.\n\n\"They don't ask for much, just a bit of kindness and food. Cooking 30 kg of rice and meat daily after teaching is hard work, but their happy faces erase all my exhaustion,\" Maya shares.\n\nThrough the Routine of Sewa funding network, we have recently started sponsoring 50% of Maya's daily grocery bills and organized a mass anti-rabies vaccination camp in her area. Support heroes like Maya by donating to the Sewa Animal Care fund!",
            category = "Volunteer Spotlight",
            author = "Sujal Maharjan",
            readTime = "5 min read",
            publishedAt = "2026-05-15T14:00:00Z",
            coverImage = "https://images.unsplash.com/photo-1548199973-03cce0bbc87b?q=80&w=800&auto=format&fit=crop"
        )
    )

    private fun initialActivities(): List<VolunteerActivity> = listOf(
        VolunteerActivity(
            id = "act-1",
            title = "Kamalpokhari Cleanup & Beautification Drive",
            desc = "Join our weekend warrior team as we collect plastic garbage, set up trash bins, and plant flowers along the walking trail.",
            category = "Cleanup",
            status = "Active",
            volunteersNeeded = 60,
            volunteersJoined = 48,
            date = "May 24, 2026",
            img = "https://images.unsplash.com/photo-1595275313093-f112e07537f1?q=80&w=800&auto=format&fit=crop"
        ),
        VolunteerActivity(
            id = "act-2",
            title = "Monsoon Tree Plantation near Bagmati Bank",
            desc = "Targeting the river bank area to prevent soil erosion during monsoons. Planting over 150 local broad-leafed trees.",
            category = "Plantation",
            status = "Planning",
            volunteersNeeded = 40,
            volunteersJoined = 18,
            date = "June 05, 2026",
            img = "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735?q=80&w=800&auto=format&fit=crop"
        ),
        VolunteerActivity(
            id = "act-3",
            title = "Stray Animal Care & Rabies Vaccination Camp",
            desc = "Partnering with local vets to vaccinate stray dogs in Patan area against rabies and treat skin infections.",
            category = "Animal Welfare",
            status = "Planning",
            volunteersNeeded = 15,
            volunteersJoined = 12,
            date = "June 12, 2026",
            img = "https://images.unsplash.com/photo-1548199973-03cce0bbc87b?q=80&w=800&auto=format&fit=crop"
        ),
        VolunteerActivity(
            id = "act-4",
            title = "Balkhu Flooding Response & Relief Prep",
            desc = "Organizing disaster relief material, sorting warm blankets, dry foods, and water filters for families in low-lying riverside areas.",
            category = "Rescue",
            status = "Completed",
            volunteersNeeded = 30,
            volunteersJoined = 32,
            date = "May 12, 2026",
            img = "https://images.unsplash.com/photo-1508873696983-2df519f0397e?q=80&w=800&auto=format&fit=crop"
        )
    )

    private fun initialCauses(): List<CauseGoal> = listOf(
        CauseGoal(
            name = "General Fund",
            target = "Rs. 10.00L",
            raised = "Rs. 7.20L",
            desc = "Coordinating civic operations, streetlight field audits, and municipal coordination dashboards.",
            pct = 72
        ),
        CauseGoal(
            name = "Stray Animal Care",
            target = "Rs. 2.00L",
            raised = "Rs. 1.20L",
            desc = "Sponsoring anti-rabies vaccination packages, post-accident care medicines, and dog feeding drives.",
            pct = 60
        ),
        CauseGoal(
            name = "Monsoon Emergency Relief",
            target = "Rs. 5.00L",
            raised = "Rs. 1.80L",
            desc = "Funding immediate flood mitigation gear, dry food kits, and clean drinking water filters for Balkhu riverside hubs.",
            pct = 36
        )
    )
}
