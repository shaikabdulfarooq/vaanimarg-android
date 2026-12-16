package com.example.vaanimarg.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage {
    EN,
    TE
}

data class AppStrings(
    val appName: String,
    val searchHint: String,
    val searchPlaceholder: String,
    val categoryAll: String,
    val categoryAutoStands: String,
    val categoryBusStands: String,
    val categoryTrafficSignals: String,
    val categoryRestaurants: String,
    val categoryHospitals: String,
    val categoryTemples: String,
    val categoryAtms: String,
    val categoryTourist: String,
    val categoryHotels: String,
    val categoryCafes: String,
    val categoryMalls: String,
    val categoryParks: String,
    val categoryEducation: String,
    val signIn: String,
    val signOut: String,
    val savedRoutes: String,
    val totalFare: String,
    val duration: String,
    val lastServiceCutoff: String,
    val directionsHere: String,
    val setAsStart: String,
    val shareWhatsApp: String,
    val addMissingAutoStand: String,
    val signalStaticDisclaimer: String,
    val signalSimDisclaimer: String,
    val permissionLocationPrompt: String,
    val permissionAudioPrompt: String,
    val greenWaveTitle: String,
    val greenWaveActive: String,
    val voiceListening: String,
    val voicePrompt: String,
    val selectLanguage: String,
    val languageEN: String,
    val languageTE: String,
    val fare: String,
    val distance: String,
    val eta: String,
    val routeDetails: String,
    val autoStandNearYou: String,
    val driverContact: String,
    val callDriver: String,
    val cancel: String,
    val confirm: String,
    val retry: String,
    val loading: String,
    val error: String,
    val noResults: String
)

val AppStringsEn = AppStrings(
    appName = "VaaniMarg",
    searchHint = "Search places, bus routes, auto stands...",
    searchPlaceholder = "Search VaaniMarg...",
    categoryAll = "All Places",
    categoryAutoStands = "Auto Stands",
    categoryBusStands = "Bus Stands",
    categoryTrafficSignals = "Traffic Signals",
    categoryRestaurants = "Restaurants",
    categoryHospitals = "Hospitals",
    categoryTemples = "Temples",
    categoryAtms = "ATMs",
    categoryTourist = "Tourist Attractions",
    categoryHotels = "Hotels",
    categoryCafes = "Cafes",
    categoryMalls = "Shopping Malls",
    categoryParks = "Parks",
    categoryEducation = "Education",
    signIn = "Sign in",
    signOut = "Sign out",
    savedRoutes = "Saved Routes",
    totalFare = "Total Fare",
    duration = "Duration",
    lastServiceCutoff = "Last Service Cutoff",
    directionsHere = "Directions Here",
    setAsStart = "Set as Start",
    shareWhatsApp = "Share on WhatsApp",
    addMissingAutoStand = "Add Missing Auto Stand",
    signalStaticDisclaimer = "Static signal timing: Subject to traffic variations.",
    signalSimDisclaimer = "Live signal timing disclaimer: Simulated schedule for testing.",
    permissionLocationPrompt = "Location permission required for navigation and 108 ambulance green-wave features.",
    permissionAudioPrompt = "Microphone permission required for vernacular voice commands.",
    greenWaveTitle = "108 Green-Wave Platform",
    greenWaveActive = "108 Ambulance Green-Wave Active",
    voiceListening = "Listening...",
    voicePrompt = "Speak in Telugu or English",
    selectLanguage = "Language / భాష",
    languageEN = "English",
    languageTE = "తెలుగు",
    fare = "Fare",
    distance = "Distance",
    eta = "ETA",
    routeDetails = "Route Details",
    autoStandNearYou = "Auto Stands Near You",
    driverContact = "Driver Contact",
    callDriver = "Call Driver",
    cancel = "Cancel",
    confirm = "Confirm",
    retry = "Retry",
    loading = "Loading...",
    error = "Something went wrong",
    noResults = "No results found"
)

val AppStringsTe = AppStrings(
    appName = "వాణిమార్గ",
    searchHint = "స్థలాలు, బస్సు మార్గాలు, ఆటో స్టాండ్‌ల కోసం వెతకండి...",
    searchPlaceholder = "వాణిమార్గలో వెతకండి...",
    categoryAll = "అన్ని స్థలాలు",
    categoryAutoStands = "ఆటో స్టాండ్లు",
    categoryBusStands = "బస్సు స్టాండ్లు",
    categoryTrafficSignals = "ట్రాఫిక్ సిగ్నల్స్",
    categoryRestaurants = "రెస్టారెంట్లు",
    categoryHospitals = "ఆసుపత్రులు",
    categoryTemples = "దేవాలయాలు",
    categoryAtms = "ఏటీఎమ్‌లు",
    categoryTourist = "సందర్శనీయ స్థలాలు",
    categoryHotels = "హోటళ్ళు",
    categoryCafes = "కేఫ్‌లు",
    categoryMalls = "షాపింగ్ మాల్స్",
    categoryParks = "పార్కులు",
    categoryEducation = "విద్యాసంస్థలు",
    signIn = "లాగిన్",
    signOut = "లాగౌట్",
    savedRoutes = "సేవ్ చేసిన మార్గాలు",
    totalFare = "మొత్తం ఛార్జీ",
    duration = "సమయం",
    lastServiceCutoff = "చివరి సర్వీస్ సమయం",
    directionsHere = "ఇక్కడికి దారితీయు",
    setAsStart = "ప్రారంభ స్థానంగా ఎంచుకో",
    shareWhatsApp = "వాట్సాప్‌లో షేర్ చేయండి",
    addMissingAutoStand = "మిస్సింగ్ ఆటో స్టాండ్ జోడించండి",
    signalStaticDisclaimer = "స్టాటిక్ సిగ్నల్ టైమింగ్: ట్రాఫిక్ హెచ్చుతగ్గులకు లోబడి ఉంటుంది.",
    signalSimDisclaimer = "లైవ్ సిగ్నల్ టైమింగ్ నిరాకరణ: పరీక్ష కోసం సిమ్యులేట్ చేసిన షెడ్యూల్.",
    permissionLocationPrompt = "నేవిగేషన్ మరియు 108 అంబులెన్స్ గ్రీన్-వేవ్ ఫీచర్ల కోసం లొకేషన్ అనుమతి అవసరం.",
    permissionAudioPrompt = "వాయిస్ కమాండ్‌ల కోసం మైక్రోఫోన్ అనుమతి అవసరం.",
    greenWaveTitle = "108 గ్రీన్-వేవ్ వేదిక",
    greenWaveActive = "108 అంబులెన్స్ గ్రీన్-వేవ్ యాక్టివ్",
    voiceListening = "వింటున్నాను...",
    voicePrompt = "తెలుగు లేదా ఇంగ్లీషులో మాట్లాడండి",
    selectLanguage = "భాష / Language",
    languageEN = "English",
    languageTE = "తెలుగు",
    fare = "ఛార్జీ",
    distance = "దూరం",
    eta = "చేరుకునే సమయం",
    routeDetails = "రౌట్ వివరాలు",
    autoStandNearYou = "మీ సమీపంలోని ఆటో స్టాండ్లు",
    driverContact = "డ్రైవర్ సంప్రదింపు సంఖ్య",
    callDriver = "డ్రైవర్‌కు కాల్ చేయండి",
    cancel = "రద్దు చేయి",
    confirm = "స్థిరీకరించు",
    retry = "మళ్ళీ ప్రయత్నించండి",
    loading = "లోడ్ అవుతోంది...",
    error = "ఏదో పొరపాటు జరిగింది",
    noResults = "ఫలితాలు ఏవీ కనుగొనబడలేదు"
)

fun getAppStrings(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> AppStringsEn
    AppLanguage.TE -> AppStringsTe
}

val LocalAppStrings = staticCompositionLocalOf { AppStringsEn }

@Composable
fun ProvideAppStrings(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val strings = getAppStrings(language)
    CompositionLocalProvider(LocalAppStrings provides strings) {
        content()
    }
}
