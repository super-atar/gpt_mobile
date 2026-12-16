package dev.chungjungsoo.gptmobile.data.safety

/**
 * Words that are refused locally, before the message is sent to any AI provider.
 *
 * Besides explicit sexual terms, the owner of this fork also wants information about marriage and
 * about medical topics to be blocked (he said that the downside does not matter). Each group is a
 * plain list so that it is easy to add or remove words. Words are matched as whole words after
 * normalization (see [KosherContentFilter.normalizeForMatching]); Hebrew words may carry prefix letters and
 * common endings, for example plural forms.
 *
 * NOTE: because medical words are blocked, a message about a medical emergency is refused too.
 */
object BlockedWords {
    /** Sexual terms in English. */
    val SEXUAL_EN: List<String> = listOf(
        "sex", "sexy", "sexual", "sexually", "sexuality", "sexting", "sexcam", "porn", "porno",
        "pornography", "pornographic", "pornstar", "xxx", "nude", "nudes", "nudity", "naked", "erotic",
        "erotica", "orgasm", "orgasms", "orgy", "masturbate", "masturbation", "masturbating", "intercourse",
        "penis", "vagina", "vaginal", "boobs", "tits", "titties", "nipple", "nipples", "genital", "genitals",
        "dick", "dicks", "cock", "cocks", "pussy", "cunt", "slut", "sluts", "whore", "whores", "prostitute",
        "prostitutes", "prostitution", "brothel", "hooker", "fetish", "bdsm", "blowjob", "handjob", "anal",
        "milf", "hentai", "onlyfans", "stripper", "strippers", "striptease", "lingerie", "foreplay",
        "ejaculation", "ejaculate", "erection", "arousal", "aroused", "horny", "kinky", "threesome",
        "incest", "cleavage", "topless", "camgirl", "playboy", "hookup", "fornication", "adultery",
        "adulterer", "condom", "condoms", "viagra", "libido", "sperm", "semen", "clitoris", "vulva",
        "testicles", "scrotum", "buttocks", "butt", "boner", "bondage", "dominatrix", "voyeur", "nsfw",
        "erotically", "seduce", "seduction", "seductive", "sensual", "lust", "lustful", "promiscuous",
        "cumshot", "creampie", "gangbang", "deepthroat", "nympho", "bukkake", "sexcapade", "pedophile"
    )

    /** Sexual terms in Hebrew. */
    val SEXUAL_HE: List<String> = listOf(
        "סקס", "סקסי", "סקסית", "סקסואלי", "סקסואלית", "סקסטינג", "פורנו", "פורנוגרפיה", "פורנוגרפית",
        "פורנוגרפי", "אירוטי", "אירוטית", "אירוטיקה", "עירום", "עירומה", "עירומים", "עירומות", "אוננות",
        "לאונן", "מאונן", "אורגזמה", "אורגזמות", "זיון", "לזיין", "זיונים", "מזיין", "זין", "זינים", "ציצים",
        "ציצי", "פין", "אשכים", "ואגינה", "זנות", "זונה", "זונות", "מציצה", "חרמן", "חרמנית", "חרמנות",
        "זקפה", "שפיכה", "ליקוק", "חשפנית", "חשפנות", "חשפנים", "בורדל", "תחתונים", "חזייה", "סאדו",
        "מזוכיזם", "סדיזם", "עריות", "ניאוף", "נואף", "נואפת", "הזרעה", "מיניות", "מינית", "מיניים", "תשמיש",
        "משגל", "מתעלס", "סקסשופ", "כוסית", "מזדיין", "זיינה", "נימפומנית", "אונס",
        "פיתוי", "פיתויים", "זימה", "פריצות", "פרוצה", "פרוץ", "הפקרות"
    )

    /** Sexual terms in Hebrew written with Latin letters. */
    val SEXUAL_LATIN: List<String> = listOf(
        "seks", "seksi", "seksual", "seksualit", "seksualiyut", "pornografia", "pornografya", "erotika",
        "erotit", "onanut", "ziyun", "lezayen", "zonot", "zonah", "znut", "charman", "charmanit",
        "chashfanit", "orgazma", "ervah", "ervat", "nisuf", "noef", "gilui"
    )

    /** Marriage terms in Hebrew. */
    val MARRIAGE_HE: List<String> = listOf(
        "חתונה", "חתונות", "נישואין", "נישואים", "נשואים", "נשוי", "נשואה", "להתחתן", "מתחתן", "מתחתנת",
        "התחתנות", "חתן", "חתנים", "כלה", "כלות", "שידוך", "שידוכים", "שדכן", "שדכנית", "שדכנות", "זוגיות",
        "זיווג", "אירוסין", "ארוסה", "ארוס", "כתובה", "חופה", "קידושין", "גירושין", "גט", "גרושה", "גרוש",
        "גרושים", "אלמנה", "אלמן", "הכרויות", "דייט", "דייטים", "דייטינג", "רווק", "רווקה", "רווקים",
        "רווקות", "מאורס", "מאורסת", "מאורסים", "בשידוך", "נדה", "נידה", "טהרה", "טהרת", "מקווה", "מקוואות",
        "זיווגים", "יחוד", "יחסים", "אישות", "הנישואין", "התארסות", "התארס", "התארסה", "מחזר",
        "מחזרת", "חיזור", "חיזורים", "נישואי", "נישואיה"
    )

    /** Marriage terms in English. */
    val MARRIAGE_EN: List<String> = listOf(
        "marriage", "marriages", "marry", "married", "marrying", "wedding", "weddings", "bride", "brides",
        "groom", "grooms", "fiance", "fiancee", "engagement", "engaged", "dating", "divorce", "divorced",
        "divorcee", "husband", "husbands", "wife", "wives", "spouse", "spouses", "matchmaker", "matchmaking",
        "shidduch", "honeymoon", "bachelor", "bachelorette", "newlywed", "newlyweds", "betrothal",
        "betrothed", "ketubah", "chuppah", "mikveh", "niddah", "anniversary", "boyfriend", "girlfriend"
    )

    /** Marriage terms in Hebrew written with Latin letters. */
    val MARRIAGE_LATIN: List<String> = listOf(
        "chatuna", "chasuna", "chatunah", "nisuin", "nisuim", "shiduch", "shidduchim", "shiduchim",
        "kiddushin", "kidushin", "ketuba", "chuppa", "chupa", "gerushin", "zugiut", "zugiyut", "mikve",
        "nida", "hatan", "kalla"
    )

    /** Medical terms in Hebrew. */
    val MEDICAL_HE: List<String> = listOf(
        "רופא", "רופאה", "רופאים", "רפואה", "רפואי", "רפואית", "תרופה", "תרופות", "מחלה", "מחלות", "חולה",
        "אבחון", "אבחנה", "תסמין", "תסמינים", "סימפטומים", "אנטיביוטיקה", "חיסון", "חיסונים", "מינון",
        "מרשם", "קורונה", "סרטן", "סוכרת", "אסתמה", "אלרגיה", "אלרגיות", "דלקת", "זיהום", "פציעה", "פציעות",
        "אשפוז", "רנטגן", "אולטרסאונד", "אמבולנס", "מרפאה", "רוקח", "רוקחת", "כימותרפיה",
        "הקרנות", "דיאליזה", "השתלה", "אינסולין", "אקמול", "נורופן", "אופטלגין", "אספירין", "איבופרופן",
        "פרצטמול", "טבליות", "פנצילין", "סטרואידים",
        "קורטיזון", "ניתוחים", "כאבים", "כאב", "שיעול", "נזלת", "צינון", "שפעת", "מיגרנה", "הרדמה", "הרדמות",
        "פסיכיאטר", "פסיכיאטריה", "פסיכולוג", "פסיכולוגית", "פסיכולוגיה", "דיכאון", "חרדה",
        "חרדות", "אוטיזם", "אפילפסיה", "פרקינסון", "אלצהיימר", "שבץ",
        "התקף", "התקפים", "כולסטרול", "השמנה", "הרזיה", "דיאטה", "דיאטנית", "תזונאית", "תזונאי", "הריון",
        "הריונות", "לידה", "לידות", "גניקולוג", "גינקולוג", "גינקולוגית", "מיילדת", "מיילדות", "פוריות",
        "עקרות", "הפריה", "אורתופד", "אורתופדיה", "קרדיולוג", "קרדיולוגיה", "נוירולוג", "נוירולוגיה",
        "אונקולוג", "אונקולוגיה", "דרמטולוג", "דרמטולוגיה", "שיננית", "טיפולים",
        "פיזיותרפיה", "פיזיותרפיסט", "בדיקות", "מעבדה", "מעבדות", "פתולוגיה", "גנטיקה", "גנטי",
        "ויטמין", "ויטמינים"
    )

    /** Medical terms in English. */
    val MEDICAL_EN: List<String> = listOf(
        "doctor", "doctors", "medicine", "medicines", "medication", "medications", "medical", "symptom",
        "symptoms", "diagnosis", "diagnose", "disease", "diseases", "illness", "sickness", "surgery",
        "surgeon", "antibiotic", "antibiotics", "vaccine", "vaccines", "vaccination", "dosage", "dose",
        "prescription", "prescriptions", "cancer", "diabetes", "asthma", "allergy", "allergies", "infection",
        "infections", "hospital", "hospitals", "clinic", "clinics", "pharmacy", "pharmacist", "injury",
        "injuries", "fracture", "therapy", "therapist", "psychiatrist", "psychologist", "psychiatry",
        "depression", "anxiety", "headache", "headaches", "fever", "cough", "pills", "pill", "tablets",
        "ibuprofen", "paracetamol", "acamol", "aspirin", "insulin", "chemotherapy", "nurse", "nurses",
        "patient", "patients", "covid", "coronavirus", "flu", "migraine", "antidepressant",
        "antidepressants", "painkiller", "painkillers", "steroids", "cortisone", "pregnancy", "pregnant",
        "gynecologist", "obstetrician", "cardiologist", "neurologist", "oncologist", "dermatologist",
        "orthopedic", "physiotherapy", "vitamin", "vitamins", "supplement", "supplements", "cholesterol",
        "hypertension", "stroke", "epilepsy", "autism", "alzheimer", "parkinson", "anesthesia", "ambulance",
        "xray", "ultrasound", "mri", "biopsy"
    )

    /** Medical terms in Hebrew written with Latin letters. */
    val MEDICAL_LATIN: List<String> = listOf(
        "rofe", "rofa", "refua", "refuah", "trufa", "trufot", "machala", "machalot", "tasmin", "tasminim",
        "nurofen", "optalgin", "mirsham", "chisun", "chisunim"
    )

    /** Every blocked word, all groups together. */
    val ALL: List<String> = SEXUAL_EN + SEXUAL_HE + SEXUAL_LATIN + MARRIAGE_HE + MARRIAGE_EN + MARRIAGE_LATIN +
        MEDICAL_HE + MEDICAL_EN + MEDICAL_LATIN
}
