package kz.edu.cookieprivacy;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * GET /home: келісімді тексереді. visits (аналитикалық) және lang (преференциялық) cookie-лері
 * тек тиісті рұқсат болғанда ғана орнатылады.
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private static final int YEAR = 365 * 24 * 3600;
    private static final String LANG_RE = "kk|ru|en";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Consent c = CookieUtil.read(req);   // null = таңдау әлі жасалмаған
        req.setAttribute("consent", c);
        // Баннер: таңдау жоқ болса немесе пайдаланушы "Таңдауды өзгерту" басса
        req.setAttribute("showBanner", c == null || "1".equals(req.getParameter("manage")));

        if (c != null && c.isAnalytics()) {
            int visits = 1;
            String saved = CookieUtil.get(req, CookieUtil.VISITS);
            if (saved != null) {
                try { visits = Math.min(Integer.parseInt(saved), 1_000_000) + 1; }
                catch (NumberFormatException e) { visits = 1; }
            }
            resp.addCookie(CookieUtil.build(req, CookieUtil.VISITS, String.valueOf(visits), YEAR));
            req.setAttribute("visits", visits);
        }

        String param = req.getParameter("lang");
        boolean paramOk = param != null && param.matches(LANG_RE);   // тек белгілі мәндер
        String lang = "kk";
        if (c != null && c.isPreferences()) {
            String saved = CookieUtil.get(req, CookieUtil.LANG);
            if (paramOk) {
                lang = param;
                resp.addCookie(CookieUtil.build(req, CookieUtil.LANG, lang, YEAR));
            } else if (saved != null && saved.matches(LANG_RE)) {
                lang = saved;
            }
        } else if (paramOk) {
            lang = param;   // келісім жоқ: тек осы бетке, cookie қойылмайды
        }
        req.setAttribute("lang", lang);
        req.setAttribute("langSaved", c != null && c.isPreferences());

        req.getRequestDispatcher("/WEB-INF/home.jsp").forward(req, resp);
    }
}
