# Cookie privacy demo (№17 СРСП)

Орындаған: **Құсайын Тұрлан**, ВТиПо 25-11  
Қабылдаған: Айтуганова Ж.Т. | Пән: Объектно-ориентированное программирование

Шағын Jakarta Servlet жобасы: cookie түрлерін көрсетеді, cookie-consent баннерін жасайды, функционалдық және аналитикалық cookie-ді тек пайдаланушы келіскеннен кейін қояды.

- Есеп (Word) және презентация: [docs/](docs/)
- Қысқаша талдау және заңмен салыстыру: [docs/ANALYSIS.md](docs/ANALYSIS.md)

## Құралдар
Java 17+, Maven 3.9+, Apache Tomcat 10.1+ (`jakarta.*`)

## Tomcat орнатпай іске қосу (ең оңай)
Тек Java 17+ және Maven керек. Жоба папкасында:
```bash
mvn compile exec:java
```
(Windows-та `run.bat` екі рет басу да жеткілікті.) Содан кейін ашыңыз: `http://localhost:8080/cookie-privacy-demo/`. Тоқтату: `Ctrl+C`.

## WAR жинап, өз Tomcat-қа орналастыру
```bash
mvn clean package
```
`target/cookie-privacy-demo.war` файлын Tomcat-тың `webapps` бумасына көшіріп, серверді іске қосыңыз.
Ашу: `http://localhost:8080/cookie-privacy-demo/`

## Архитектура
```
Браузер ──GET /home──▶ HomeServlet ──forward──▶ WEB-INF/home.jsp
        ──POST /consent─▶ ConsentServlet ──redirect──▶ /home
```
| Класс / файл | Міндеті |
|---|---|
| `Consent` | Келісім күйі (өзгермейтін объект); `v1.` + 3 бит: `v1.010` = тек аналитика |
| `CookieUtil` | Cookie жасау, жою, оқу; қауіпсіздік атрибуттары бір жерде |
| `ConsentServlet` | `POST /consent`: `all`, `save`, `none`; рұқсатсыз cookie-лерді жояды |
| `HomeServlet` | `GET /home`: келісімді тексеріп, `visits` және `lang` cookie-лерін тек рұқсат болса қояды |
| `home.jsp` | Баннер мен бет мазмұны (JSTL, `session="false"`) |
| `SecurityHeadersFilter` | CSP, `nosniff`, `Referrer-Policy`, UTF-8 |

`HttpSession` құрылмайды, сондықтан `JSESSIONID` cookie-і жіберілмейді.

## Cookie кестесі
| Cookie | Санаты | Мерзімі | Атрибуттар |
|---|---|---|---|
| `consent` | қажетті | 180 күн | HttpOnly, SameSite=Lax, HTTPS-те Secure |
| `lang` | функционалдық | 365 күн | HttpOnly, SameSite=Lax, HTTPS-те Secure |
| `visits` | аналитикалық | 365 күн | HttpOnly, SameSite=Lax, HTTPS-те Secure |

Маркетингтік санат баннерде көрсетіледі, бірақ бұл демода маркетингтік cookie қойылмайды.

## Тексеру сценарийі
| № | Әрекет | Күтілетін нәтиже |
|---|---|---|
| 1 | Бетті бірінші рет ашу | Баннер бар; cookie жоқ, `JSESSIONID` жоқ |
| 2 | «Барлығынан бас тарту» | Тек `consent=v1.000` |
| 3 | «Барлығын қабылдау» | `consent=v1.111`; `visits=1`, әр жаңартуда +1 |
| 4 | «Таңдауды өзгерту» → тек аналитика → «Таңдауды сақтау» | `consent=v1.010`; `visits` бар, `lang` жоқ |
| 5 | «Келісімді қайтарып алу» | `visits` және `lang` жойылады; `consent=v1.000` |
| 6 | DevTools → Application → Cookies | HttpOnly, SameSite=Lax; HTTPS-те Secure |
| 7 | `consent` мәнін қолмен `v1.9` деп өзгерту | `parse()` null қайтарады, баннер қайта шығады |
| 8 | `/home?lang=de` (функционалдық келісім бар) | `lang` cookie-і қойылмайды (тек kk, ru, en) |

## Шектеулер
- Код Maven/Tomcat-та іске қосылып өлшенген жоқ; нәтижелер күтілетін мәндер.
- `POST /consent` үшін CSRF-токен жоқ (SameSite=Lax ішінара қорғайды). Келесі қадам.
- Демо оқу мақсатында, заңгерлік қорытынды емес.

## GitHub-қа жүктеу
```bash
git init
git add .
git commit -m "Cookie privacy consent demo"
git branch -M main
git remote add origin https://github.com/USERNAME/REPOSITORY.git
git push -u origin main
```
`.github/workflows/build.yml` әр push сайын жобаны Maven-мен жинайды.
