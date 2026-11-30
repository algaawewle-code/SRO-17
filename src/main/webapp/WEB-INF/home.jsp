<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="${lang}">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>Cookie және құпиялылық демосы</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<header class="top">
  <div class="top-text">
    <h1>Cookie және пайдаланушы деректерінің құпиялылығы</h1>
    <p>№17 СРСП: cookie түрлері, келісім баннері, ҚР заңымен салыстыру</p>
    <p class="author">Орындаған: Құсайын Тұрлан, ВТиПо 25-11</p>
  </div>
</header>

<main>
  <section class="panel">
    <h2>Қазіргі таңдауыңыз</h2>
    <c:choose>
      <c:when test="${empty consent}">
        <p class="pill">Әзірге таңдау жасалмаған.</p>
      </c:when>
      <c:otherwise>
        <p class="pill">Келісім сақталған (<code>consent=${consent.serialize()}</code>)</p>
        <ul class="states">
          <li>Қажетті: әрқашан қосулы</li>
          <li>Функционалдық (тіл): ${consent.preferences ? 'иә' : 'жоқ'}</li>
          <li>Аналитикалық (кіру саны): ${consent.analytics ? 'иә' : 'жоқ'}</li>
          <li>Маркетингтік: ${consent.marketing ? 'иә' : 'жоқ'} (бұл демода маркетингтік cookie қойылмайды)</li>
        </ul>
      </c:otherwise>
    </c:choose>

    <c:if test="${not empty visits}">
      <p>Сіз бұл бетке <b>${visits}</b> рет кірдіңіз.</p>
    </c:if>

    <p>
      <c:choose>
        <c:when test="${lang == 'ru'}">Язык интерфейса: русский.</c:when>
        <c:when test="${lang == 'en'}">Interface language: English.</c:when>
        <c:otherwise>Интерфейс тілі: қазақша.</c:otherwise>
      </c:choose>
      <a href="?lang=kk">kk</a> · <a href="?lang=ru">ru</a> · <a href="?lang=en">en</a>
      <c:if test="${not empty consent and not langSaved}">
        <span class="muted small">(функционалдық cookie-ге келісім жоқ: таңдау сақталмайды)</span>
      </c:if>
    </p>

    <c:if test="${not empty consent}">
      <div class="row">
        <a class="btn" href="?manage=1">Таңдауды өзгерту</a>
        <form method="post" action="${pageContext.request.contextPath}/consent">
          <button class="secondary" name="action" value="none">Келісімді қайтарып алу</button>
        </form>
      </div>
    </c:if>
  </section>

  <section class="panel">
    <h2>Бұл сайттағы cookie-лер және олардың жіктелуі</h2>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Cookie</th><th>Санаты</th><th>Мақсаты</th><th>Орнатушы</th><th>Мерзімі</th><th>Келісім</th></tr></thead>
        <tbody>
          <tr><td><code>consent</code></td><td>қажетті</td><td>Таңдауды есте сақтау</td><td>first-party</td><td>180 күн</td><td>Керек емес</td></tr>
          <tr><td><code>lang</code></td><td>функционалдық</td><td>Интерфейс тілі (kk, ru, en)</td><td>first-party</td><td>365 күн</td><td>Керек</td></tr>
          <tr><td><code>visits</code></td><td>аналитикалық</td><td>Кіру санағышы</td><td>first-party</td><td>365 күн</td><td>Керек</td></tr>
        </tbody>
      </table>
    </div>
    <p class="muted small">Барлық cookie: HttpOnly, SameSite=Lax; HTTPS-те Secure қосылады. Үшінші тарап cookie-і жоқ. Қосымша HttpSession құрмайды, сондықтан <code>JSESSIONID</code> жіберілмейді.</p>
    <h3>JavaScript көретін cookie-лер</h3>
    <p class="muted small">Барлық cookie HttpOnly болғандықтан, <code>document.cookie</code> бос болуы тиіс:</p>
    <pre id="jsCookies" class="code">…</pre>
  </section>
</main>

<c:if test="${showBanner}">
  <div class="shade"></div>
  <section class="banner" role="dialog" aria-modal="true" aria-labelledby="banner-title">
    <h2 id="banner-title">Cookie таңдауы</h2>
    <p>Біз cookie қолданамыз. Қажетті cookie қызмет жұмысы үшін міндетті; қалғанын өзіңіз таңдайсыз.</p>
    <form method="post" action="${pageContext.request.contextPath}/consent">
      <label class="choice"><input type="checkbox" checked disabled> Қажетті <small>Әрқашан қосулы: таңдауыңызды есте сақтайды</small></label>
      <label class="choice"><input type="checkbox" name="preferences" ${consent.preferences ? 'checked' : ''}> Функционалдық (тіл) <small>Интерфейс тілін есте сақтайды</small></label>
      <label class="choice"><input type="checkbox" name="analytics" ${consent.analytics ? 'checked' : ''}> Аналитикалық (кіру саны) <small>Бетке неше рет кіргеніңізді санайды</small></label>
      <label class="choice"><input type="checkbox" name="marketing" ${consent.marketing ? 'checked' : ''}> Маркетингтік <small>Жарнамалық бақылау (бұл демода қолданылмайды)</small></label>
      <div class="buttons">
        <button class="secondary" name="action" value="none">Барлығынан бас тарту</button>
        <button class="secondary" name="action" value="save">Таңдауды сақтау</button>
        <button name="action" value="all">Барлығын қабылдау</button>
      </div>
    </form>
  </section>
</c:if>

<footer>Оқу мақсатындағы үлгі, заңгерлік қорытынды емес. Автор: Құсайын Тұрлан.</footer>
<script src="${pageContext.request.contextPath}/assets/app.js" defer></script>
</body>
</html>
