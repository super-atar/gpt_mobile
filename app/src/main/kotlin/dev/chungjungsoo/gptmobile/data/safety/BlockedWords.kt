package dev.chungjungsoo.gptmobile.data.safety

/**
 * Words that are refused locally, before the message is sent to any AI provider.
 *
 * Only sexual terms are listed. The owner wants them blocked even in innocent questions. Marriage and
 * medical topics are NOT blocked. Each group is a plain list so that it is easy to add or remove words.
 * Words are matched as whole words after normalization (see [KosherContentFilter.normalizeForMatching]);
 * Hebrew words may carry prefix letters and common endings, for example plural forms.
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
        "cumshot", "creampie", "gangbang", "deepthroat", "nympho", "bukkake", "sexcapade", "pedophile",
        "sexed", "sexier", "sexiest", "sexless", "sexpot", "sexshop", "sexstore", "sextape", "sextoy",
        "sextoys", "sexologist", "sexology", "intimacy", "intimate", "intimately", "coitus", "copulate",
        "copulation", "fuck", "fucking", "fucked", "fucker", "fucks", "motherfucker", "cum", "cumming",
        "cums", "jizz", "wank", "wanker", "wanking", "jerkoff", "jackoff", "fap", "fapping", "dildo",
        "dildos", "vibrator", "vibrators", "buttplug", "pornhub", "xvideos", "xnxx", "redtube", "youporn",
        "chaturbate", "livejasmin", "stripchat", "brazzers", "bangbros", "playmate", "centerfold", "nudist",
        "nudism", "naturist", "nakedness", "undress", "undressing", "lapdance", "escorts", "callgirl",
        "callgirls", "pimp", "pimps", "pimping", "harlot", "harlots", "floozy", "hussy", "slutty", "whorish",
        "skank", "bimbo", "nymphomaniac", "nymphomania", "pervert", "perverts", "perverted", "perversion",
        "pervy", "lecher", "lecherous", "lewd", "lewdness", "obscene", "obscenity", "indecent", "indecency",
        "smut", "smutty", "raunchy", "steamy", "naughty", "seductress", "temptress", "breasts", "bosom",
        "busty", "areola", "areolas", "thong", "thongs", "panties", "gstring", "pubic", "pubes", "labia",
        "anus", "rimjob", "rimming", "fisting", "fellatio", "cunnilingus", "sodomy", "sodomize", "oralsex",
        "analsex", "handjobs", "blowjobs", "footjob", "titjob", "squirt", "squirting", "kinks", "fetishes",
        "fetishist", "domination", "sadism", "sadist", "masochism", "masochist", "swinger", "swingers",
        "orgies", "cuckold", "cuckolding", "hotwife", "voyeurism", "exhibitionist", "exhibitionism",
        "upskirt", "peeping", "peepshow", "nudie", "nudies", "softcore", "xrated", "pornos", "pornsite",
        "pornsites", "lusting", "lascivious", "libidinous", "carnal", "carnality", "concubine", "concubines",
        "mistress", "mistresses", "paramour", "aphrodisiac", "aphrodisiacs", "erogenous", "orgasmic",
        "ejaculated", "ejaculating", "erections", "arouse", "arouses", "arousing", "foreskin", "hymen",
        "virginity", "deflower", "deflowering", "contraception", "contraceptive", "contraceptives",
        "spermicide", "lube", "lubes", "genitalia", "crotch"
    )

    /** Sexual terms in Hebrew. */
    val SEXUAL_HE: List<String> = listOf(
        "סקס", "סקסי", "סקסית", "סקסואלי", "סקסואלית", "סקסטינג", "פורנו", "פורנוגרפיה", "פורנוגרפית",
        "פורנוגרפי", "אירוטי", "אירוטית", "אירוטיקה", "עירום", "עירומה", "עירומים", "עירומות", "אוננות",
        "לאונן", "מאונן", "אורגזמה", "אורגזמות", "זיון", "לזיין", "זיונים", "מזיין", "זין", "זינים", "ציצים",
        "ציצי", "פין", "אשכים", "ואגינה", "זנות", "זונה", "זונות", "מציצה", "חרמן", "חרמנית", "חרמנות",
        "זקפה", "שפיכה", "ליקוק", "חשפנית", "חשפנות", "חשפנים", "בורדל", "תחתונים", "חזייה", "סאדו",
        "מזוכיזם", "סדיזם", "עריות", "ניאוף", "נואף", "נואפת", "הזרעה", "מיניות", "מינית", "מיניים", "תשמיש",
        "משגל", "מתעלס", "סקסשופ", "כוסית", "מזדיין", "זיינה", "נימפומנית", "אונס", "פיתוי", "פיתויים",
        "זימה", "פריצות", "פרוצה", "פרוץ", "הפקרות", "אינטימי", "אינטימית", "אינטימיות", "אינטימיים",
        "זיונית", "מזיינת", "יזיין", "מזדיינת", "אונן", "אוננתי", "מאוננת", "אוננים", "ליקוקים", "סקסולוגיה",
        "סקסולוג", "סקסולוגית", "ויברטור", "דילדו", "קונדום", "קונדומים", "מחשוף", "מעורטל", "מעורטלת",
        "ערווה", "ערוה", "בעילה", "בועל", "התעלסות", "מתעלסים", "נואפים", "ניאופים", "פילגש", "פילגשים",
        "מאהב", "מאהבת", "מאהבים", "זמה", "מופקר", "מופקרת", "שרמוטה", "שרמוטות", "חרמנים", "כוסיות",
        "זיינתי", "עכוז", "עכוזים", "פות", "פטמה", "פטמות", "קליטוריס", "בולבול",
        "הזדיינות", "מזדיינים", "פורנוגרפים", "פורנוגרפיות", "עירומי", "לעירום", "מעורטלים", "שדיים", "שדיה",
        "חשפניות", "סקסים", "סקסיות", "תשמישי", "אורגיה", "אורגיות", "אורגיית", "ליטוף", "ליטופים",
        "תאוות",
        "תאוותנית", "תאוותן", "זקור", "זקורה", "זקפות", "אוננו", "מאוננים", "הוללות", "הוללים",
        "מופקרות", "פרוצות", "פרוצים"
    )

    /** Sexual terms in Hebrew written with Latin letters. */
    val SEXUAL_LATIN: List<String> = listOf(
        "seks", "seksi", "seksual", "seksualit", "seksualiyut", "pornografia", "pornografya", "erotika",
        "erotit", "onanut", "ziyun", "lezayen", "zonot", "zonah", "znut", "charman", "charmanit",
        "chashfanit", "orgazma", "ervah", "ervat", "nisuf", "noef", "gilui", "ziun", "ziunim", "zayen",
        "mezayen", "mitzayen", "kusit", "kusiot", "charmanim", "charmanut", "onan", "nipuf", "niuf",
        "mishgal", "tashmish", "erva", "arva", "pilegesh", "meahev", "meahevet", "shirmuta", "sharmuta",
        "bolbol", "chashfan", "chashfanim", "chashfanut", "eroti", "erotiyut", "seksologia", "seksolog",
        "kondom", "kondomim", "ptema", "nartik", "sharmutot", "mezaynim", "zonati", "zonatit"
    )

    /** Every blocked word, all groups together. */
    val ALL: List<String> = SEXUAL_EN + SEXUAL_HE + SEXUAL_LATIN
}
