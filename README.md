# Лаб 15 — Git workflow, PR review, CI

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

**Овог нэр:** Түмэннасан Мөнхцэцэн

**Оюутны код:** B232270025

**Гүйцэтгэсэн хэлбэр:** Ганцаараа (Хэсэг 3-ын ганцаарчилсан хувилбар: өөрийн review + AI review)

**Орчин** (`results/versions.txt`):

```text
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
OS name: "linux", version: "6.6.114.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** (`validate` үе шат) — кодын хэв маяг (`checkstyle.xml`), тестийн кодыг ч шалгана
2. **Surefire** (`test` үе шат) — нэгжийн тестүүд, нэг ч тест унавал улаан
3. **JaCoCo** (`verify` үе шат) — шугамын хамралт **80%-иас доош** бол улаан

---

## Хэсэг 1: Хамгаалагдсан main

`main` branch-д **branch ruleset** тохируулсан:

| Тохиргоо | Утга |
|---|---|
| Target | `main` (default branch) |
| Enforcement status | Active |
| Bypass list | Хоосон |
| Restrict deletions | Идэвхтэй |
| Require a pull request before merging | Идэвхтэй, Required approvals = **0** (ганцаараа — GitHub авторыг өөрийн PR-ыг approve хийлгэдэггүй) |
| Require status checks to pass | Идэвхтэй, шаардлагатай check: **`build`** |
| Require branches to be up to date before merging | Идэвхтэй |
| Block force pushes | Идэвхтэй |

`main` руу шууд push хийхэд GitHub татгалзсан (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

---

## Хэсэг 2-3: PR #1 — multiply, divide ба review

**PR #1:** https://github.com/Monkhtsetsen/ProgramTestLab15/pull/1

`multiply`, `divide` (0-д хуваахад `IllegalArgumentException`) нэмж, эхний хувилбарт 6 тест бичсэн. Локал дээр эхний оролдлого Checkstyle-ийн 10 зөрчлөөр (`){` зайгүй, `if(`, `b==0`, `a/b`, `{` дараагийн мөрөнд) унасан тул засаад ногоон болгосны дараа push хийсэн.

Review: PR нээснээс 1+ цагийн дараа өөрийн PR-аа `review-checklist.md`-ээр шалгаж, мөн diff-ийг AI туслахад review хийлгэсэн (бүрэн гаралт: `review-ai.md`). Олдвор бүрийн шийдвэрийг PR-д inline сэтгэгдэл (A1, A3, A4, A8) болон нэгдсэн сэтгэгдлээр (A2, A5, A6, A7, A9) баримтжуулсан. Засвар бүгд commit `8ff42c5`-д орсон.

| # | Олдвор | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|---|
| A1 | `divide(Integer.MIN_VALUE, -1)` overflow болж `MIN_VALUE`-г чимээгүй буцаана | 1. Зөв байдал | **Зассан** — `ArithmeticException` шидэх шалгалт + `divideOverflowThrows` тест |
| A2 | `multiply(Integer.MAX_VALUE, 2)` int overflow-оор `-2` буцаана | 1. Зөв байдал | **Зассан** — `Math.multiplyExact` + `multiplyOverflowThrows` тест |
| A3 | Сөрөг хуваарь, хуваагдагч 0, хуваарь ±1 гэсэн BVA тохиолдлууд тестлэгдээгүй | 2. Тестүүд | **Зассан** — `divideByNegative`, `divideZeroDividend`, `divideByOneAndMinusOne` тест |
| A4 | `assertThrows` exception-ий мессежийг шалгаагүй | 2. Тестүүд | **Зассан** — `ex.getMessage()`-ийг `assertEquals`-аар шалгасан |
| A5 | Javadoc `**/`-ээр төгссөн, `divide`-д `@throws` алга | 3. Уншигдах байдал | **Зассан** — `*/` болгож, `@throws` нэмсэн |
| A6 | Метод, тестүүдийн хооронд хоосон мөр алга, илүү зай | 3. Уншигдах байдал | **Зассан** |
| A7 | Аюулгүй байдлын асуудал олдсонгүй | 4. Аюулгүй байдал | Санал нийлсэн — өөрчлөлт шаардлагагүй |
| A8 | `divide` бүхэл тоо буцаадаг — `double` буцаах уу? | 5. Дизайн | **Няцаасан** — TODO-д `divide(int a, int b)` гэж заасан, `add`, `subtract` ч `int` буцаадаг; бутархай хариу тусдаа шаардлага |
| A9 | Commit мессеж `"test nemsen"` утга илэрхийлэхгүй, угтваргүй | 6. Процесс | **Хүлээн зөвшөөрсөн** — хуучин commit-ыг force push-гүйгээр засах боломжгүй тул `8ff42c5`-аас эхлэн `fix:`/`test:` угтвар хэрэглэсэн |

Засварын дараа: `0 Checkstyle violations`, `Tests run: 15`, `All coverage checks have been met`, CI ногоон → Squash and merge.

---

## Хэсэг 4: PR #2 — улаан CI-ийг зориуд үзэх

**PR #2:** https://github.com/Monkhtsetsen/ProgramTestLab15/pull/2

PR #2 гурван commit-той, commit бүрийн CI-ийн үр дүн PR-ын Checks түүхэд хадгалагдсан:

| Commit | Өөрчлөлт | CI | Локал лог |
|---|---|---|---|
| `70841b9` | `Percent_Of`-ийг зориуд муу хэв маягаар, тестгүй нэмсэн | ❌ Checkstyle | `results/pr2-1-checkstyle.txt` |
| `adb925a` | Зөвхөн хэв маягийг зассан (`percentOf`, `{}`, `a * 100.0 / b`) | ❌ JaCoCo | `results/pr2-2-coverage.txt` |
| `caa1618` | `percentOf`-д 2 тест (`b == 0` салааг оролцуулан) нэмсэн | ✅ Ногоон | `results/pr2-3-green.txt` |

**1-р commit — Checkstyle-ийн 6 зөрчил:**

```text
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[42,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[43,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[44,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[44,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[44,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
[ERROR] src/main/java/mn/edu/must/sqat/Calculator.java:[44,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check (checkstyle-check) on project lab15-review-ci: You have 6 Checkstyle violations.
```

**2-р commit — JaCoCo-гийн хаалга (тестүүд давсан ч хамралт хүрээгүй):**

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.75, but expected minimum is 0.80
[INFO] BUILD FAILURE
```

Лабын удирдамжид 0.70 гэж заасан ч PR #1-ийн review-ээр `divide`-д overflow шалгалт нэмсэн тул нийт мөрийн тоо өссөн: 12 мөрөөс `percentOf`-ийн тестгүй 3 мөр хасагдаж 9/12 = **0.75** болсон.

**3-р commit — ногоон:**

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

**Яагаад эхний логт JaCoCo гараагүй вэ?** Maven-ий lifecycle үе шатууд дарааллаар ажилладаг: `validate → compile → test → package → verify`. `pom.xml`-д Checkstyle-ийн `check` goal-ыг хамгийн эхний `validate` үе шатанд, JaCoCo-гийн `check`-ийг хамгийн сүүлийн `verify` үе шатанд холбосон. Нэг үе шат унавал Maven дараагийнхыг ажиллуулдаггүй тул 1-р commit дээр build `validate` дээр зогсож, тест ч, хамралтын шалгалт ч ажиллаагүй. Тиймээс хаалгуудыг нэг нэгээр нь харахын тулд эхлээд хэв маягийг засах шаардлагатай байсан.

---

## Дүгнэлт

Review нь CI-ийн огт барьж чадахгүй алдааг олсон: PR #1-ийн эхний хувилбар 0 Checkstyle зөрчилтэй, бүх тест давсан, хамралт 80%-иас дээш байсан ч `divide(Integer.MIN_VALUE, -1)` болон `multiply`-ийн int overflow буруу хариуг чимээгүй буцааж байсан. CI зөвхөн бичигдсэн тестийг ажиллуулдаг тул байхгүй тест, тестлэгдээгүй хязгаарын утгыг (сөрөг хуваарь, ±1) зөвхөн хүн checklist-ээр бодож олдог. Харин CI нь хүний нүдээр алгасах механик алдааг найдвартай барьсан: эхний оролдлогын 10 хэв маягийн зөрчил, PR #2-ын `Percent_Of` нэр, `{}`-гүй `if`, хамралт 0.75 болж буурсныг хүн review дээр анзаарахгүй өнгөрөх магадлалтай байсан. PR #1 ~100 мөр, PR #2 ~20 мөр кодтой байсан тул diff-ийг бүтэн уншиж, сэтгэгдэл бүрт тодорхой мөрөөр хариулах боломжтой байсан нь Лекц 15-ын "жижиг PR, түргэн эргэлт" зарчмыг батлав. Ганцаараа хийхэд өөрийн кодоо "өөр хүний нүдээр" харах хэцүү байсан ч 1 цаг завсарласны дараа overflow болон дутуу тестүүдийг өөрөө олсон бөгөөд AI review нь хэв маяг, процессын олдворуудыг нэмж өгсөн (дэлгэрэнгүй харьцуулалтыг доор үзнэ үү). Хамгаалагдсан `main` нь улаан CI-тай PR болон шууд push-ийг техникийн хувьд хориглож байгаа нь процессыг хүний сахилга батаас хамааралгүй болгож байна. Энэ процессыг (feature branch → PR → checklist review → ногоон CI → merge) курсын төслүүддээ, ялангуяа багаар ажиллахдаа хэрэглэнэ.

---

## Нэмэлт даалгавар: AI-г эхний шүүлтүүр болгох

PR #1-ийн diff-ийг AI туслахад өгч `review-checklist.md`-ийн 6 чиглэлээр review хийлгэсэн (бүрэн гаралт: `review-ai.md`). Ганцаараа хийсэн тул "хүн" гэдэг нь PR нээснээс 1+ цагийн дараа AI-ийн гаралтыг уншихаас **өмнө** хийсэн өөрийн review юм.

| # | Олдвор | Чиглэл | AI олсон | Хүн олсон | Дүгнэлт |
|---|---|---|---|---|---|
| A1 | `divide(Integer.MIN_VALUE, -1)` overflow | 1. Зөв байдал | ✅ | ✅ | Жинхэнэ — зассан |
| A2 | `multiply` int overflow | 1. Зөв байдал | ✅ | ✅ | Жинхэнэ — зассан |
| A3 | Сөрөг хуваарь, 0 хуваагдагч, ±1 тест алга | 2. Тестүүд | ✅ | ✅ | Жинхэнэ — зассан |
| A4 | Exception-ий мессежийг шалгаагүй | 2. Тестүүд | ✅ | ✅ | Жинхэнэ — зассан |
| A5 | Javadoc `**/`, `@throws` алга | 3. Уншигдах байдал | ✅ | — | Жинхэнэ — зассан |
| A6 | Хоосон мөр, илүү зай | 3. Уншигдах байдал | ✅ | — | Жинхэнэ — зассан |
| A8 | `divide` `double` буцаах уу? | 5. Дизайн | ✅ | — | **Худал дохио** — шаардлагад `int` гэж заасан |
| A9 | Commit мессеж утгагүй | 6. Процесс | ✅ | — | Жинхэнэ — дараагийн commit-уудаас хэрэгжүүлсэн |

A7 (аюулгүй байдал — асуудалгүй) нь олдвор биш дүгнэлт тул тооцоонд оруулаагүй. **AI:** 8 олдвор, үүнээс 7 жинхэнэ, 1 худал дохио → **худал дохионы хувь 1/8 = 12.5%**. **Хүн:** 4 олдвор, бүгд жинхэнэ; AI-аас өөр, зөвхөн хүний олсон олдвор байгаагүй.

AI-ийн худал дохионы хувь (12.5%) Лекц 15-д дурдсан ~25%-иас бага гарсан нь diff маш жижиг (~50 мөр код), энгийн арифметик байсантай холбоотой гэж үзэж байна. Цорын ганц худал дохио (A8) нь AI төслийн шаардлагыг (TODO-д `int` гэж заасныг) мэдэхгүй байснаас үүссэн — өөрөөр хэлбэл AI контекст дутуу үед шийдвэрийг хүн гаргах ёстой. Хамгийн чухал зөв байдлын болон тестийн олдворуудыг (A1–A4) хүн ч, AI ч хоёулаа олсон бол хэв маяг, процессын жижиг олдворуудыг (A5, A6, A9) зөвхөн AI олсон тул AI нь хүний анхаарал алгасдаг "уйтгартай" зүйлсийг барихад илүү хэрэгтэй байв. Иймд AI-г эхний шүүлтүүр болгон ашиглаж, олдвор бүрийг хүн шүүж хүлээн авах/няцаах нь үр дүнтэй гэж дүгнэлээ.

---

## Локал ажиллуулах

```bash
mvn -B verify
```

Шууд `main`-д push хийхгүй! Feature branch → PR → review → CI ногоон → merge. PR бүрийг `review-checklist.md`-ээр шалгана.
