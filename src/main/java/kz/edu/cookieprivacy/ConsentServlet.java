package kz.edu.cookieprivacy;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * POST /consent: action = all | save | none (әдепкі: none).
 * Рұқсат берілмеген санаттың cookie-лері бірден жойылады: келісімді қайтарып алу да осы жерде.
 */
@WebServlet("/consent")
public class ConsentServlet extends HttpServlet {
    private static final int HALF_YEAR = 180 * 24 * 3600;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        Consent c;
        if ("all".equals(action)) {
            c = Consent.all();
        } else if ("save".equals(action)) {
            c = new Consent(req.getParameter("preferences") != null,
                            req.getParameter("analytics") != null,
                            req.getParameter("marketing") != null);
        } else {
            c = Consent.none(); // әдепкі: бас тарту
        }
        resp.addCookie(CookieUtil.build(req, CookieUtil.CONSENT, c.serialize(), HALF_YEAR));
        if (!c.isAnalytics()) resp.addCookie(CookieUtil.expire(req, CookieUtil.VISITS));
        if (!c.isPreferences()) resp.addCookie(CookieUtil.expire(req, CookieUtil.LANG));
        resp.sendRedirect(req.getContextPath() + "/home");   // Post/Redirect/Get
    }
}
