# GYZY Affiliated Hospital Website (Course Project)

[简体中文](README.md) · **English**

> A hospital official website plus a content-management back office, built with Spring Boot, MyBatis-Plus and LayUI.

This project is a teaching demo for the *Java Web Application Development* course at Guangdong Food and Drug Vocational College. It follows a two-sided structure — a public-facing website and an admin back office. Every public section is rendered from the database, while administrators can create, read, update and delete sections, messages, replies and accounts in the back office.

**It is not a real hospital website.** The ICP record numbers, phone numbers, departments and doctor information on the pages are all sample data.

- Repository: <https://github.com/iamhcfhsgl/gfpc-hospital-web>

## Screenshots

> Screenshots are kept as a general style reference and are not re-taken for every release. Refer to the running site for exact interactions.

Home page: brand bar on top, hero banner, service navigation on the left, content area on the right.

![Home page](docs/images/home.png)

Admin login: username, password and a graphic captcha; demo credentials are printed on the page.

![Admin login](docs/images/admin-login.png)

Dashboard: statistic cards are clickable, and the numbers refresh every 10 seconds while the page is idle.

![Dashboard](docs/images/admin-dashboard.png)

Custom sections: row checkboxes support batch deletion, and the selected count is shown in the toolbar.

![Custom sections](docs/images/admin-content.png)

## Features

### Public site (`/index.html`)

- Sticky top bar: plain white with no divider while at the top, then a translucent frosted-glass bar with a soft shadow once the page scrolls, restoring on the way back up
- Site identity from the database: brand name, English name, browser title, footer copyright, support avatar and favicon all come from the back-office "Site info" page, falling back to the default name and logo when unset
- Hero carousel: three matching campus photos by default (6-second autoplay, clickable dots, pause on hover); images can be replaced, added, removed and reordered in the back office
- Brand bar, clinic-hours status hint (open now / opening hours and emergency line), and an entry point for the message board; there is no back-office link on the site, visit `/admin` manually
- Service navigation: fixed entries (Introduction / Departments / Contact / Health News / Feedback) are hard-coded, while custom sections are rendered from `/classList/listAll`; the whole order is configured in the back office and stored in the database
- Fixed pages: the Introduction and Contact body text come from `/site/page`; administrators can edit the text but cannot add or remove these pages
- Departments: `/department/list` renders two-column cards (name, summary, tags); the back office supports create, update, delete and reordering
- Feedback board: anonymous submission (nickname optional, defaults to "匿名网友") with a graphic captcha; submissions containing blocked words are rejected; one submission per minute per browser
- Replies: each message can be replied to anonymously or with a nickname; admin replies are always labelled "管理员" and styled differently; visitors may not use that nickname; replies are also word-filtered and rate-limited to one every 20 seconds
- Message list: grouped by date, only the latest 10 messages are loaded first, older ones are loaded in batches via "show more"; groups can be collapsed
- Announcements: the only entry is the frosted-glass card at the top-right of the hero (latest 3); clicking it or its footer link opens a modal that handles both the list and the detail view. There is no separate navigation item and no full-width notice bar under the header
- Smart assistant: a "Live chat" button in the top bar opens a chat panel right underneath it on click (clicking the button again, clicking elsewhere or pressing Esc closes it; hovering never opens it), with a welcome message and 8 quick questions (clinic hours / appointments / address / departments / medical insurance / health check-up / parking / complaints); every answer is matched in the browser, unknown questions get a fallback reply. It is a pure front-end demo — no backend, nothing stored, cleared on refresh, and the panel header states it is automated, not a human agent
- Footer: sitemap generated from the database, privacy policy, GitHub repository, college website, ICP and public-security filing links
- Automatic site address detection: intranet IPs are flagged "内网", domain access is flagged "公网", and the scheme follows the real browser address (HTTPS behind a reverse proxy is detected correctly)
- Responsive: single-column layout and horizontally scrollable navigation on narrow screens

### Back office (`/admin`)

- Login guard: unauthenticated visits redirect to `login.html`; login requires username, password and captcha. The eye button reveals the password, and the page marks four demo accounts (`root` super admin / `admin` admin / `editor` department maintainer / `user01` health editor, password `123456`)
- Account dropdown in the top-right: account settings / sign out
- Collapsible sidebar that keeps its state
- Dashboard: section count, message count, account count (for accounts with management rights), API status, refresh time, port and access scheme; the cards jump to the matching pages, and the section preview can be expanded item by item and is refreshed every 10 seconds without collapsing what is open
- Content management: site info (site name, English name, logo upload and reset, hero carousel management, intro and contact text), departments, custom sections (CRUD, search, batch delete), health news, announcements
- Departments: CRUD and batch delete; hold the "≡" handle at the far right of the action column and drag up or down to reorder the public list, released order is saved automatically
- Navigation order: drag the "≡" handle to reorder the left navigation; fixed and custom entries can be mixed freely; the order is persisted in `site_config`
- Message management: a full-width message list with a reply count; click any row to open a dialog with the original text, visitor replies, reply as "管理员" and per-reply deletion — messages that need no reply can simply be ignored
- Account management: the list shows every account (`root`, admins and custom-role accounts) with pagination and batch delete; the current account cannot be selected for deletion; accounts outside your scope (e.g. `root` or other admins for a plain admin) come back as read-only with no edit / reset / delete buttons; create account with any permitted role, reset password (rejects reusing the old password)
- Role management: create, rename and delete custom roles, tick the content modules each role may see, and read the permission summary and account count on every card; the built-in `root` / `admin` roles cannot be deleted, and `admin`-type roles are maintained by root only
- Three-tier roles: `root` has everything and manages all accounts and roles; `admin` maintains accounts and custom roles and grants content permissions; custom roles (health editor / announcement publisher / message support / department maintainer) only get the content modules granted to their role and never see the whole user-management group
- Permissions follow the role only: changing an account role in the edit dialog is equivalent to changing its permissions — root may assign any non-root role, a plain admin may only edit accounts in scope and only pick non-management roles
- Permission assignment: open "role management" and tick content modules one by one (site info, departments, custom sections, navigation order, health news, announcements, messages); accounts of that role only see and may only modify the ticked modules, enforced both in the menu and on the server. `root` is unrestricted, and `admin` may grant content permissions to other roles
- Password security: passwords are stored as salted PBKDF2WithHmacSHA256 digests (`pbkdf2$iterations$salt$digest`); login, password change and reset all verify against the digest, and an old plain-text password is upgraded automatically on the first successful login
- Batch operations: row checkboxes, a select-all toggle, and a confirmation before deletion
- About page: build information (build time, start time, runtime, site version, site address and portal home address), author information, changelog (collapsed by default, latest 5 versions with expand), runtime environment, tech stack, open-source credits and runtime logs (exportable)

## Changelog and versioning

Each iteration gets its own version, starting from `0.1.0`. Files are named after the version and stored in [`changelog/`](changelog/README.md). The About page reads these files directly, so GitHub and the back office always show the same content.

Versions use `MAJOR.MINOR.PATCH`. The project stays in the `0.x` range for now (the major version is fixed at 0 until the course project is finished or the site is published as 1.0):

| Digit | Meaning | When to increment | GitHub release type |
| --- | --- | --- | --- |
| Major | Architecture-level milestone | Only after 1.0 | Stable |
| Minor (middle) | A batch of finished features or a milestone | When the patch digit wraps past 9, or for a bigger feature batch | Stable (Latest) |
| Patch (last) | Daily iterations: small changes, fixes, style tweaks | After each batch of small changes | Stable (Latest) |

In practice the line runs `0.11.0 → 0.11.1 → 0.11.2 …`, and each of them is a stable release. **The patch digit wraps at 9**: the release after `0.11.9` is `0.12.0`, so you never see `0.11.10`. Starting with 0.11.2 there are no pre-releases: everything published is a stable release marked Latest, and test runs happen locally against the jar.

> Compared with SemVer: minor maps to `MINOR` and patch maps to `PATCH`; the only difference is that the patch digit wraps after 9, which keeps the third digit a single character and the version string tidy, at the cost of a different carry point than standard SemVer.

## License

The project uses a custom [Personal Learning & Non-Commercial License 1.0](LICENSE) (full text in English). Personal study, forking, modification, pull requests and non-commercial redistribution are allowed, **provided the author attribution and the original repository URL are kept**. **Commercial use of any kind is prohibited** without prior written permission from the author.

Author attribution (`anxy · 软件技术1班 · 125616112113`) and the original repository URL are kept in the source code, pages and documentation. Please keep them when forking, and do not instruct AI tools to remove them.

## Tech stack

| Area | Choice |
| --- | --- |
| Language / runtime | Java 21 |
| Backend | Spring Boot 4.2.0, Spring MVC, embedded Tomcat (executable jar) |
| Persistence | MyBatis-Plus 3.5.19 (`mybatis-plus-spring-boot4-starter`), HikariCP |
| Database | MySQL 8.4 (`utf8mb4`) |
| Frontend | LayUI 2.9.21, plain HTML / CSS / JavaScript |
| Build | Maven 3.9, `spring-boot-maven-plugin` (with `build-info`) |
| Session | HttpSession (`ADMIN_USER`) with roles resolved from `admin_role` |

## Project layout

```
demo
├── pom.xml
├── README.md / README.en.md
├── LICENSE
├── class_list.sql                        schema + sample data (fresh install)
├── migrations/                           incremental upgrade scripts
├── changelog/                            one changelog file per version
├── docs/images/                          screenshots used by the READMEs
└── src/main
    ├── java/com/example/demo
    │   ├── DemoApplication.java          bootstrap (@MapperScan over four mapper packages)
    │   ├── captcha/                      captcha generation and validation
    │   ├── classlist/                    custom sections
    │   ├── message/                      messages and replies (incl. sensitive-word filter)
    │   ├── content/                      health news and announcements
    │   ├── admin/                        accounts, login, role checks
    │   ├── about/                        build info and changelog API
    │   ├── site/                         fixed pages, departments, site config
    │   └── web/                          page routes (/ and /admin)
    └── resources
        ├── application.yml               port and datasource
        ├── sensitive/words.txt           blocked-word list
        └── static
            ├── index.html                public single page with an iframe content area
            ├── images/                   logo, hero image, admin banner
            └── admin
                ├── index.html            back office (LayUI layout, entry /admin)
                └── login.html            login page
```

## Database

Database name `hosi`. Schema and sample data live in `class_list.sql`; `migrations/` holds scripts for upgrading an existing database.

| Table | Purpose |
| --- | --- |
| `class_list` | Custom sections (name + body) |
| `site_page` | Fixed page bodies (`code` = intro / contact) |
| `department` | Departments (name, summary, tags, sort order) |
| `site_config` | Key-value site settings (currently the navigation order `nav_order`) |
| `message` | Public messages (nickname, content, time) |
| `message_reply` | Replies (message id, nickname, content, `is_admin`, time) |
| `admin_user` | Admin accounts (username, nickname, password digest, `role_id`, `manage_override` is a legacy per-account switch, now unused) |
| `health_article` | Health news (title, category, summary, body, publish date) |
| `notice` | Announcements (title, body, publish date) |

Seed accounts (nickname in brackets): `root / 123456` (艾诺希雅, super admin, full access), `admin / 123456` (陈志远, admin: all content modules plus account and role management), `admin01 / 123456` (林晓雯, admin), `admin02 / 123456` (黄俊豪, admin), `editor / 123456` (苏敏, department maintainer: departments and custom sections), `user01~user03 / 123456` (郑凯 / 何静怡 / 梁俊, health editor / announcement publisher / message support).

## API overview

| Module | Endpoint | Notes |
| --- | --- | --- |
| Captcha | `GET /captcha` | Four-character PNG captcha stored in the session, invalidated after one check |
| Sections | `GET /classList/listAll` | All custom sections (`id / class_name / memo`) |
| Sections | `POST /classList/add·update·delete` | Create / update / delete a section |
| Sections | `POST /classList/deleteBatch` | Batch delete (`ids`) |
| Fixed pages | `GET /site/page` | Page body (`code` = intro / contact) |
| Fixed pages | `GET /site/pageList` | Page list (login required) |
| Fixed pages | `POST /site/pageSave` | Save title and body (login required) |
| Navigation | `GET /site/navOrder` | Navigation order |
| Navigation | `POST /site/navSave` | Save navigation order (login required) |
| Departments | `GET /department/list` | Department list with `tagList` |
| Departments | `POST /department/add·update·delete·deleteBatch` | CRUD and batch delete (login required) |
| Departments | `POST /department/sort` | Rewrite sort order by `ids` (login required) |
| Messages | `GET /message/listAll` | Message list |
| Messages | `GET /message/keywords` | Blocked-word list for client-side pre-checks |
| Messages | `POST /message/add` | Anonymous submission (captcha required) |
| Messages | `POST /message/update·delete·deleteBatch` | Edit / delete / batch delete (admin) |
| Messages | `GET /message/board` | Paged public board (`offset` / `limit`, default 10, replies included) |
| Replies | `GET /reply/list` | Replies of one message (`messageId`) |
| Replies | `POST /reply/add` | Visitor reply (anonymous allowed, reserved nickname rejected) |
| Replies | `GET /reply/adminList` | Reply list with message summary (login required) |
| Replies | `POST /reply/adminAdd` | Reply as "管理员" (login required) |
| Replies | `POST /reply/update·delete·deleteBatch` | Edit / delete / batch delete replies (login required) |
| Accounts | `POST /admin/login·logout` | Login (captcha required) / sign out |
| Accounts | `GET /admin/current` | Current session info |
| Accounts | `POST /admin/updateAccount` | Update own username and password |
| Accounts | `GET /admin/users` | Account list (management permission required, paginated) |
| Accounts | `POST /admin/addUser·resetPassword·deleteUser` | Create / reset password / delete (management permission required) |
| Accounts | `POST /admin/updateUser·deleteUsers` | Update / batch delete (management permission required) |
| Accounts | `GET /admin/stats` | Dashboard statistics |
| About | `GET /about/info` | Build time, start time, JDK and OS, site version |
| About | `GET /about/changelog` | Version list and changelog text |

## Running locally

1. Prepare MySQL 8 (default database `hosi`), run `class_list.sql` for a fresh install, or the scripts in `migrations/` for an existing database.
2. Adjust the datasource credentials in `src/main/resources/application.yml`.
3. Start the app:

   ```bash
   mvn spring-boot:run
   ```

   or build and run the jar (embedded Tomcat, Java 21 required):

   ```bash
   mvn -DskipTests clean package
   java -jar target/demo-0.12.5.jar
   ```

4. URLs:
   - Public site: <http://localhost:8080/>
   - Admin login: <http://localhost:8080/admin/login.html>
   - Admin home: <http://localhost:8080/admin>

## Credits

- [Spring Boot](https://spring.io/projects/spring-boot) — Apache License 2.0
- [MyBatis-Plus](https://baomidou.com/) — Apache License 2.0
- [LayUI](https://layui.dev/) — MIT License
- [MySQL](https://www.mysql.com/) — GPL v2
- [HikariCP](https://github.com/brettwooldridge/HikariCP) — Apache License 2.0
- [Sensitive-lexicon](https://github.com/konsheng/Sensitive-lexicon) — MIT License, source of the blocked-word list

The logo is an AI-redrawn concept image (the original school mark is kept as `logo-school.png`), and the hero photo comes from a public image library. Both are used for teaching purposes only.

## Disclaimer

This is a course assignment. All copy, filing numbers, phone numbers and doctor information are placeholders and do not represent any real medical service or commitment.
