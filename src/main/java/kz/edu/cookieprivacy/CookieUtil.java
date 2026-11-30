package kz.edu.cookieprivacy;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/** Cookie жасау, жою және оқу: қауіпсіздік атрибуттары бір жерде беріледі. */
final class CookieUtil {
    static final String CONSENT = "consent", VISITS = "visits", LANG = "lang";

    private CookieUtil() {}

    static Cookie build(HttpServletRequest req, String name, String value, int maxAgeSeconds) {
        Cookie c = new Cookie(name, value);
        String ctx = req.getContextPath();
        c.setPath(ctx.isEmpty() ? "/" : ctx);   // тек осы қосымшаға жіберіледі
        c.setMaxAge(maxAgeSeconds);
        c.setHttpOnly(true);
        c.setSecure(req.isSecure());            // HTTPS-те Secure; http://localhost-та cookie жоғалмайды
        c.setAttribute("SameSite", "Lax");      // Servlet 6.0
        return c;
    }

    /** Max-Age=0 және сол Path: браузер cookie-ді жояды. */
    static Cookie expire(HttpServletRequest req, String name) { return build(req, name, "", 0); }

    static String get(HttpServletRequest req, String name) {
        Cookie[] all = req.getCookies();
        if (all == null) return null;
        for (Cookie c : all) if (name.equals(c.getName())) return c.getValue();
        return null;
    }

    /** null = таңдау әлі жасалмаған немесе cookie мәні жарамсыз. */
    static Consent read(HttpServletRequest req) { return Consent.parse(get(req, CONSENT)); }
}
