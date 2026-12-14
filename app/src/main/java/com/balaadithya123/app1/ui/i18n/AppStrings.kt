package com.balaadithya123.app1.ui.i18n

import androidx.compose.runtime.compositionLocalOf
import com.balaadithya123.app1.data.model.AppLanguage

data class AppStrings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    // Language Picker & Voice Trigger
    val chooseLanguageTitle: String = "Choose App Language",
    val chooseLanguageSubtitle: String = "Simple everyday words — easy to read and talk to Builderco",
    val appLanguageLabel: String = "App Language",
    val voiceAssistantTitle: String = "Builderco Voice Call",
    val voiceCallBannerTitle: String = "Talk to Builderco Assistant",
    val voiceCallBannerSubtitle: String = "Speak naturally in your language — find pros, update jobs, or check rates",
    val startVoiceCall: String = "Start Voice Call",

    // Bottom Navigation & Tabs
    val navHome: String = "Home",
    val navBookings: String = "Bookings",
    val navMessages: String = "Messages",
    val navMore: String = "More",
    val navDashboard: String = "Dashboard",
    val navLeads: String = "Leads",
    val navPassbook: String = "Passbook",
    val navProfile: String = "Profile",
    val navOverview: String = "Overview",
    val navTeam: String = "Team",
    val navProjects: String = "Projects",

    // Customer Home Screen
    val heroLine1: String = "The right people.",
    val heroLine2: String = "The right help.",
    val heroSubtitle: String = "Find trusted professionals for every\njob, right around you.",
    val searchPlaceholder: String = "Search for services...",
    val exploreServices: String = "Explore services",
    val viewAll: String = "View all",
    val prosNearYou: String = "Professionals near you",
    val materialsSectionTitle: String = "Materials & Supply Agencies",
    val materialsSectionSubtitle: String = "Sand, cement, bricks & steel • Direct depot rates",
    val seeAll: String = "See all",
    val materialsSuppliersTitle: String = "Materials & Suppliers",
    val materialsSuppliersSubtitle: String = "Stock up from suppliers near you.",
    val fixItTodayTitle: String = "Fix it today.",
    val fixItTodayBody: String = "Book verified pros who are available right now.",
    val findAPro: String = "Find a pro",
    val allServices: String = "All services",
    val sortTopRated: String = "Top rated",
    val sortNearest: String = "Nearest",
    val sortLowestPrice: String = "Lowest price",
    val availableNow: String = "Available Now",
    val checkSchedule: String = "Check Schedule",
    val reviewsLabel: String = "reviews",
    val trustedBadge: String = "TRUSTED & VERIFIED",
    val trustedTitle: String = "Join Builderco as a Verified Pro",
    val trustedCta: String = "Register",
    val selectAreaTitle: String = "Select Area / Locality",
    val useGpsLocation: String = "Use Current GPS Location",
    val popularLocalities: String = "Popular Localities",
    val applyLabel: String = "Apply",
    val cancelLabel: String = "Cancel",

    // Soft empty-state shown when nothing is registered within the 60 km radius.
    val comingSoonHeadline: String = "We're growing in {place} 🌱",
    val comingSoonBody: String = "No verified professionals listed within 60 km of {place} yet. We're onboarding pros nearby, so please check back soon — or choose a nearby area.",

    // Categories
    val catElectrician: String = "Electrician",
    val catPlumber: String = "Plumber",
    val catCleaning: String = "Cleaning",
    val catPainting: String = "Painting",
    val catCarpenter: String = "Carpenter",
    val catAcRepair: String = "AC Repair",
    val catMason: String = "Mason",
    val catAppliance: String = "Appliance Repair",
    val catMore: String = "More",

    // Messages & Concierge
    val messagesTitle: String = "Messages & Assistant",
    val messagesSubtitle: String = "Concierge matching, voice help & callbacks",
    val resetLabel: String = "Reset",
    val conciergeTab: String = "Concierge",
    val callbacksTab: String = "Callbacks",
    val chatInputPlaceholder: String = "Describe the repair or job...",

    // Worker Portal & Project Cards
    val availableTodayTitle: String = "Available for Jobs Today",
    val availableTodaySubtitle: String = "Customers see you at top of search",
    val urgentTodayTitle: String = "Urgent Same-Day Visits",
    val urgentTodaySubtitle: String = "Emergency repair dispatch badge",
    val awayWindowTitle: String = "Away / Vacation Window",
    val assignedProjectsHeader: String = "Assigned Agency Projects",
    val completedJobsHeader: String = "Completed Jobs",
    val noAgencyProjectsTitle: String = "No agency projects assigned",
    val allJobsCompletedTitle: String = "All assigned jobs completed",
    val statusAssigned: String = "Assigned",
    val statusInProgress: String = "In Progress",
    val statusCompleted: String = "Completed",
    val startWork: String = "Start Work",
    val markDone: String = "Mark Done",
    val callClient: String = "Call Client",
    val whatsappLabel: String = "WhatsApp",
    val reopenLabel: String = "Reopen",
    val jobFinishedSynced: String = "Job finished • Synced with agency",
    val swipeToMarkDoneHint: String = "Swipe card left or right to mark completed",
    val swipeDragLabel: String = "Swipe to Mark Done",
    val swipeReleaseLabel: String = "Release to Complete",
    val editWorkerProfile: String = "Edit Worker Profile",
    val saveProfileChanges: String = "Save Profile Changes",

    // Agency Portal
    val assignProjectBtn: String = "Assign Project",
    val agencyInviteCodeTitle: String = "Your Agency Invite Code",
    val agencyInviteCodeSub: String = "Share with workers to link them to your team",
    val editAgencyProfile: String = "Edit Agency Profile",
    val saveAgencyProfile: String = "Save Agency Profile",

    // Account, Auth & Settings
    val accountPortalsTitle: String = "Account & Portals",
    val signInTitle: String = "Sign in to Builderco",
    val signInButton: String = "Sign In",
    val signOutButton: String = "Sign Out",
    val darkThemeTitle: String = "Obsidian Dark Theme",
    val darkThemeSubtitle: String = "Warm cream light / Obsidian dark",

    // Live Voice Assistant Call UI
    val voiceLiveBadge: String = "LIVE VOICE CALL",
    val listeningNow: String = "Listening... speak now",
    val thinkingNow: String = "Checking & doing it...",
    val speakingNow: String = "Speaking reply...",
    val tapMicToTalk: String = "Tap mic & talk naturally",
    val handsFreeCallOn: String = "Auto-listen call ON",
    val handsFreeCallOff: String = "Tap-to-talk mode",
    val typeOrSpeakHint: String = "Or type a message in this language...",
    val speakerOn: String = "Speaker On",
    val speakerMuted: String = "Muted",
    val endCall: String = "End Call",
    val trySayingLabel: String = "Try saying:"
) {
    fun categoryLabel(canonical: String): String = when (canonical.lowercase().trim()) {
        "electrician" -> catElectrician
        "plumber" -> catPlumber
        "cleaning" -> catCleaning
        "painting" -> catPainting
        "carpenter" -> catCarpenter
        "ac repair" -> catAcRepair
        "mason" -> catMason
        "appliance repair" -> catAppliance
        "more" -> catMore
        else -> canonical
    }
}

val LocalAppStrings = compositionLocalOf { AppStrings() }

data class GlobalAssistantActions(
    val onOpenLanguagePicker: () -> Unit = {},
    val onOpenVoiceAssistant: () -> Unit = {}
)

val LocalGlobalAssistantActions = compositionLocalOf { GlobalAssistantActions() }

fun stringsForLanguage(code: String?): AppStrings = when (AppLanguage.fromCode(code)) {
    AppLanguage.ENGLISH -> AppStrings()
    AppLanguage.TAMIL -> TamilStrings
    AppLanguage.TELUGU -> TeluguStrings
    AppLanguage.MALAYALAM -> MalayalamStrings
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.KANNADA -> KannadaStrings
}
