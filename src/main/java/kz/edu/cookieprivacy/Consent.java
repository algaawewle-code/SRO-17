package kz.edu.cookieprivacy;

/**
 * Келісім күйі: өзгермейтін (immutable) объект.
 * Cookie мәні: "v1." + үш бит (preferences, analytics, marketing), мысалы v1.010.
 */
public final class Consent {
    private final boolean preferences, analytics, marketing;

    public Consent(boolean preferences, boolean analytics, boolean marketing) {
        this.preferences = preferences;
        this.analytics = analytics;
        this.marketing = marketing;
    }

    public static Consent none() { return new Consent(false, false, false); }
    public static Consent all() { return new Consent(true, true, true); }

    public boolean isPreferences() { return preferences; }
    public boolean isAnalytics() { return analytics; }
    public boolean isMarketing() { return marketing; }

    public String serialize() {
        return "v1." + bit(preferences) + bit(analytics) + bit(marketing);
    }

    /** Пішімі дұрыс емес болса null қайтарады: баннер қайта көрсетіледі. */
    public static Consent parse(String s) {
        if (s == null || !s.matches("v1\\.[01]{3}")) return null;
        return new Consent(s.charAt(3) == '1', s.charAt(4) == '1', s.charAt(5) == '1');
    }

    private static char bit(boolean b) { return b ? '1' : '0'; }
}
