# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

Овог нэр: **Б.Мөнгөншагай**

Оюутны код: **B232270013**

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026 намар).
Кино театрын тасалбарын үнийг спецификациас тестлэж, заагийн болон
тооцооллын алдааг илрүүлэн засах ажил.

Репозиторий: [B232270013/lab16](https://github.com/B232270013/lab16).

## Ажиллуулсан орчин

`results/versions.txt`-ийн гаралт:

```text
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2, mixed mode, sharing)
Apache Maven 3.10.2 (61b8bc355f4c4325463c22aa9afe4e7811a290f8)
Maven home: /usr/share/java/maven
Java version: 17.0.21.1, vendor: Arch Linux, runtime: /usr/lib/jvm/java-17-openjdk
Default locale: en, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "linux", version: "6.18.68-1-lts", arch: "amd64", family: "unix"
```

## Тест дизайн ба эхний үр дүн

[EP, BVA болон 67 тохиолдлын төлөвлөгөө](test-design.md)-г
`28b6bff` (`alham1`) commit-д шинэ тестээс өмнө хадгалсан.
Starter-ийн 8 тестийг өөрчлөөгүй. Тэдгээр нь бүгд ногоон бөгөөд JaCoCo-ийн
мөрийн хамралт 18/18 буюу 100% байсан
([verify](results/mvn-verify-start.txt), [JaCoCo CSV](results/jacoco-start.csv)).

`TicketPricingSpecTest`-ийн 67 шинэ тохиолдолтой нийлээд 75 тест ажиллахад
14 нь унасан, 61 нь амжилттай, error болон skipped тус бүр 0.
Checkstyle зөрчил 0. Бодит гаралт: [mvn-test-red.txt](results/mvn-test-red.txt).

Энэ орчинд Maven-ийн үндсэн cache бичих эрхгүй, сүлжээ хязгаарлагдсан тул
өмнө татагдсан dependency-уудын хуулбарыг `/tmp/lab16-m2`-д ашиглав.
Тест ажиллуулсан команд:

```bash
set -o pipefail
mvn -o -Dmaven.repo.local=/tmp/lab16-m2 -B test 2>&1 | tee results/mvn-test-red.txt
```

## Илрүүлсэн алдаанууд

Мөрийн дугаар нь starter-ийн `TicketPricing.java`-д хамаарна.
Доорх expected/actual мөрүүд `results/mvn-test-red.txt`-д бий.
14 унасан тест нь гурван өөр кодын байрлал дахь алдаанаас үүссэн.

| Алдаа № | Мөр / код | Спецификаци | Баригч тест ба бодит зөрүү | Төрөл |
|---------|-----------|-------------|--------------------------|-------|
| B1 | 36: `age <= 6` | Үнэгүй нас 0–5; 6 насны үнэ 5000 | `basePriceAtBoundaries(6, 5000)` (T5): `expected: <5000> but was: <0>` | Зааг, off-by-one |
| B2 | 42: `age > 65` | Ахмадын үнэ 65 наснаас эхэлж 4000 | `basePriceAtBoundaries(65, 4000)` (T13): `expected: <4000> but was: <10000>` | Зааг, off-by-one |
| B3 | 55: `price + price / 20` | Амралтын өдөр суурь үнийн 20% нэмнэ; `/ 20` нь 5% | `finalPriceAcrossPartitions(30, true, 9, 12000)` (T32): `expected: <12000> but was: <10500>` | Хувь тооцооллын томьёо |

`finalPriceAtAgeBoundaries` нь насны заагийн алдаа эцсийн үнэд дамжиж байгааг
бас илрүүлсэн. `finalPriceAcrossPartitions`-ийн яг дүн шалгасан assertion нь
амралтын өдөр болон бүлгийн хөнгөлөлт хавсарсан үеийг хамарсан.

## Засварын дараах шалгалт

B1-д үнэгүй насны дээд хязгаарыг `age <= 5`, B2-д ахмадын доод хязгаарыг
`age >= 65`, B3-д амралтын өдрийн нэмэгдлийг `price * 20 / 100` болгож засав.
Starter-ийн 8 болон спецификацийн 67 тестийг өөрчлөөгүй.
Шинэ тестүүд болон улаан үр дүнг `6fc6d4a` (`heseg 3`), зөвхөн
`src/main`-ийн гурван засварыг `7f82612` (`heseg3`) commit-д тус тус хадгалсан.

```bash
set -o pipefail
mvn -o -Dmaven.repo.local=/tmp/lab16-m2 -B clean verify 2>&1 | tee results/mvn-verify-fixed.txt
```

[Шалгалтын гаралт](results/mvn-verify-fixed.txt): 75 тест бүгд амжилттай,
failure/error/skipped тус бүр 0, Checkstyle зөрчил 0, `BUILD SUCCESS`.
[JaCoCo](results/jacoco-fixed.csv): мөрийн хамралт 18/18 (100%),
салаалалтын хамралт 16/16 (100%); 80%-ийн хамралтын хаалга давсан.

## PIT-ийн анхны оролдлого

PIT-ийг starter-ийн 8 тест ногоон үед `test-compile`-тай ажиллуулсан боловч
энэ орчин `Operation not permitted` алдаагаар зогсоосон.
[Оролдлогын гаралт](results/pit-start-blocked.txt)-ыг хадгалсан.
Mutation score хэмжигдээгүй тул жишээ тоог бодит үр дүн болгон ашиглаагүй.
Засварын дараах PIT-ийн өмнөх/дараах хэмжилт хараахан хийгдээгүй.

## Шалгах командууд

Java 17 болон Maven суулгасан орчинд:

```bash
mvn -B clean verify
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage
```

JaCoCo тайлан `target/site/jacoco/index.html`, PIT тайлан
`target/pit-reports/index.html`-д үүснэ.
`clean verify` нь Checkstyle, JUnit тестүүд, мөрийн хамралтын 80%-ийн
босгыг дараалан шалгана.

## Дүгнэлт

Эквивалент ангиудаар нас, өдөр, бүлгийн оролтуудыг ангилж тестийн хүрээг тогтоосон.
Заагийн утгын шинжилгээгээр 6 болон 65 насны буруу үнийг илрүүлсэн.
Амралтын өдрийн үнийг яг дүнгээр шалгасан тестүүд 20%-ийн оронд 5% нэмдэг алдааг барьсан.
Starter-ийн найман тест насны аюулгүй дундаж утгыг шалгасан учраас насны хоёр алдааг илрүүлээгүй.
Тэдгээрийн амралтын өдрийн сул assertion нь үнэ өссөн эсэхийг л шалгасан тул нэмэгдлийн буруу хэмжээг зөвшөөрсөн.
Анхны кодын мөрийн хамралт 100% байсан ч шинэ тестүүдийн 14 тохиолдол унасан нь хамралт дангаараа зөв байдлыг батлахгүйг харуулсан.
Гурван алдааг код дээр зассаны дараа тестүүдийг өөрчлөхгүйгээр нийт 75 тест ногоон болсон.
Mutation score нь кодын зориудын өөрчлөлтийг тест илрүүлэх чадварыг хэмждэг боловч энэ орчны эхний PIT оролдлого бүтэлгүйтсэн тул бодит score-ийг хараахан харьцуулах боломжгүй байна.
Бодит төсөлд спецификациас тестээ эхэлж гарган, улаан үр дүнг хадгалж, засварыг тусдаа commit-оор оруулан CI болон mutation testing-ээр шалгах урсгалыг ашиглана.
