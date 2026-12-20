# Лаб 16 — Спецификацид тулгуурласан тест дизайн

Үнэний эх сурвалж: `TicketPricing.java`-гийн Javadoc. Хүлээгдэх үнийг
хэрэгжүүлэлтээс бус, доорх дүрмээс тооцов. Энэ дизайныг шинэ JUnit тестүүдээс
өмнө тусдаа commit-д хадгална. Starter-ийн 8 тестийг хэвээр хадгална.

## 1. Equivalence partitioning (EP)

### basePrice(age)

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 төгрөг |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 төгрөг |
| E4 | Том хүн | 18 <= age <= 64 | 10000 төгрөг |
| E5 | Ахмад | 65 <= age <= 120 | 4000 төгрөг |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

### finalPrice(age, weekend, groupSize)

Насны E1–E6 ангиуд мөн үйлчилнэ.

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Энгийн өдөр | weekend = false | Суурь үнэд нэмэгдэлгүй |
| F2 | Амралтын өдөр | weekend = true | Суурь үнэ дээр 20% нэмнэ |
| F3 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F4 | Хөнгөлөлтгүй бүлэг | 1 <= groupSize <= 9 | Хөнгөлөлтгүй |
| F5 | Хөнгөлөлттэй бүлэг | groupSize >= 10 | Нэмэгдлийн дараах үнээс 15% хөнгөлнө |

Тооцооны дараалал: суурь үнэ → амралтын өдрийн нэмэгдэл → бүлгийн хөнгөлөлт.
Бүх тооцоо `int`. Бүлгийн тоонд дээд хязгаар заагаагүй тул `Integer.MAX_VALUE`
хүчинтэй. Хоёр оролт зэрэг хүчингүй үед exception-ийн мессеж, шалгах дарааллыг
спецификаци тогтоогоогүй; зөвхөн `IllegalArgumentException` төрлийг шалгана.

## 2. Boundary value analysis (BVA)

Зааг бүрийн хоёр тал болон хөрш утгыг сонгов. Давхардсан утгыг төлөвлөгөөнд
нэг л удаа оруулав.

| Зааг | Тестлэх утгууд | Хүлээгдэх үр дүн / зорилго |
|------|----------------|--------------------------|
| Нас -1 / 0 | -1, 0, 1 | Exception, 0, 0; насны доод хязгаар |
| Нас 5 / 6 | 4, 5, 6, 7 | 0, 0, 5000, 5000; үнэгүй/хүүхэд |
| Нас 17 / 18 | 16, 17, 18, 19 | 5000, 5000, 10000, 10000; хүүхэд/том хүн |
| Нас 64 / 65 | 63, 64, 65, 66 | 10000, 10000, 4000, 4000; том хүн/ахмад |
| Нас 120 / 121 | 119, 120, 121, 122 | 4000, 4000, exception, exception; насны дээд хязгаар |
| Бүлэг 0 / 1 | -1, 0, 1, 2 | Exception, exception, хөнгөлөлтгүй, хөнгөлөлтгүй |
| Бүлэг 9 / 10 | 8, 9, 10, 11 | Хөнгөлөлтгүй, хөнгөлөлтгүй, 15%, 15% |
| boolean хоёр утга | false, true | Нэмэгдэлгүй / яг 20% нэмэгдэл |
| int хязгаар | -2147483648, 2147483647 | Насанд exception; бүлгийн доод утгад exception, дээд утгад 15% хөнгөлөлт |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тестийн invocation болно. Ижил зорилготой мөрүүдийг
`@ParameterizedTest` + `@CsvSource`-аар бүлэглэнэ. Exception-ийг
`assertThrows`, үнийг `assertEquals`-оор шалгана.

Хүчинтэй дөрвөн насны ангийг өдөр ба бүлгийн хоёр сонголттой огтлолцуулахад
дараах 16 хувилбар гарна. Үнэгүй тасалбар нэмэгдэл, хөнгөлөлтийн дараа ч 0 байна.
Эерэг үнийн жишээ: `10000 + 10000 * 20 / 100 = 12000`,
дараа нь `12000 * 85 / 100 = 10200`.

| ID | JUnit метод | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|-------------|----------|------------------|-----------|
| T1 | basePriceAtBoundaries | basePrice(0) | 0 | E2 зааг |
| T2 | basePriceAtBoundaries | basePrice(1) | 0 | E2 зааг |
| T3 | basePriceAtBoundaries | basePrice(4) | 0 | E2 зааг |
| T4 | basePriceAtBoundaries | basePrice(5) | 0 | E2 зааг |
| T5 | basePriceAtBoundaries | basePrice(6) | 5000 | E3 зааг |
| T6 | basePriceAtBoundaries | basePrice(7) | 5000 | E3 зааг |
| T7 | basePriceAtBoundaries | basePrice(16) | 5000 | E3 зааг |
| T8 | basePriceAtBoundaries | basePrice(17) | 5000 | E3 зааг |
| T9 | basePriceAtBoundaries | basePrice(18) | 10000 | E4 зааг |
| T10 | basePriceAtBoundaries | basePrice(19) | 10000 | E4 зааг |
| T11 | basePriceAtBoundaries | basePrice(63) | 10000 | E4 зааг |
| T12 | basePriceAtBoundaries | basePrice(64) | 10000 | E4 зааг |
| T13 | basePriceAtBoundaries | basePrice(65) | 4000 | E5 зааг |
| T14 | basePriceAtBoundaries | basePrice(66) | 4000 | E5 зааг |
| T15 | basePriceAtBoundaries | basePrice(119) | 4000 | E5 зааг |
| T16 | basePriceAtBoundaries | basePrice(120) | 4000 | E5 зааг |
| T17 | basePriceRejectsInvalidAge | basePrice(-2147483648) | IllegalArgumentException | E1 |
| T18 | basePriceRejectsInvalidAge | basePrice(-1) | IllegalArgumentException | E1 |
| T19 | basePriceRejectsInvalidAge | basePrice(121) | IllegalArgumentException | E6 |
| T20 | basePriceRejectsInvalidAge | basePrice(122) | IllegalArgumentException | E6 |
| T21 | basePriceRejectsInvalidAge | basePrice(2147483647) | IllegalArgumentException | E6 |
| T22 | finalPriceAcrossPartitions | finalPrice(3, false, 9) | 0 | E2 / F1 / F4 |
| T23 | finalPriceAcrossPartitions | finalPrice(3, false, 10) | 0 | E2 / F1 / F5 |
| T24 | finalPriceAcrossPartitions | finalPrice(3, true, 9) | 0 | E2 / F2 / F4 |
| T25 | finalPriceAcrossPartitions | finalPrice(3, true, 10) | 0 | E2 / F2 / F5 |
| T26 | finalPriceAcrossPartitions | finalPrice(12, false, 9) | 5000 | E3 / F1 / F4 |
| T27 | finalPriceAcrossPartitions | finalPrice(12, false, 10) | 4250 | E3 / F1 / F5 |
| T28 | finalPriceAcrossPartitions | finalPrice(12, true, 9) | 6000 | E3 / F2 / F4 |
| T29 | finalPriceAcrossPartitions | finalPrice(12, true, 10) | 5100 | E3 / F2 / F5 |
| T30 | finalPriceAcrossPartitions | finalPrice(30, false, 9) | 10000 | E4 / F1 / F4 |
| T31 | finalPriceAcrossPartitions | finalPrice(30, false, 10) | 8500 | E4 / F1 / F5 |
| T32 | finalPriceAcrossPartitions | finalPrice(30, true, 9) | 12000 | E4 / F2 / F4 |
| T33 | finalPriceAcrossPartitions | finalPrice(30, true, 10) | 10200 | E4 / F2 / F5 |
| T34 | finalPriceAcrossPartitions | finalPrice(70, false, 9) | 4000 | E5 / F1 / F4 |
| T35 | finalPriceAcrossPartitions | finalPrice(70, false, 10) | 3400 | E5 / F1 / F5 |
| T36 | finalPriceAcrossPartitions | finalPrice(70, true, 9) | 4800 | E5 / F2 / F4 |
| T37 | finalPriceAcrossPartitions | finalPrice(70, true, 10) | 4080 | E5 / F2 / F5 |
| T38 | finalPriceAtGroupBoundaries | finalPrice(30, false, 1) | 10000 | F4 |
| T39 | finalPriceAtGroupBoundaries | finalPrice(30, false, 2) | 10000 | F4 |
| T40 | finalPriceAtGroupBoundaries | finalPrice(30, false, 8) | 10000 | F4 |
| T41 | finalPriceAtGroupBoundaries | finalPrice(30, false, 11) | 8500 | F5 |
| T42 | finalPriceAtGroupBoundaries | finalPrice(30, false, 2147483647) | 8500 | F5 |
| T43 | finalPriceRejectsInvalidGroup | finalPrice(30, false, -2147483648) | IllegalArgumentException | F3 / F1 |
| T44 | finalPriceRejectsInvalidGroup | finalPrice(30, true, -2147483648) | IllegalArgumentException | F3 / F2 |
| T45 | finalPriceRejectsInvalidGroup | finalPrice(30, false, -1) | IllegalArgumentException | F3 / F1 |
| T46 | finalPriceRejectsInvalidGroup | finalPrice(30, true, -1) | IllegalArgumentException | F3 / F2 |
| T47 | finalPriceRejectsInvalidGroup | finalPrice(30, false, 0) | IllegalArgumentException | F3 / F1 |
| T48 | finalPriceRejectsInvalidGroup | finalPrice(30, true, 0) | IllegalArgumentException | F3 / F2 |
| T49 | finalPriceRejectsInvalidAge | finalPrice(-2147483648, false, 10) | IllegalArgumentException | E1 / F5 |
| T50 | finalPriceRejectsInvalidAge | finalPrice(-2147483648, true, 10) | IllegalArgumentException | E1 / F5 |
| T51 | finalPriceRejectsInvalidAge | finalPrice(-1, false, 10) | IllegalArgumentException | E1 / F5 |
| T52 | finalPriceRejectsInvalidAge | finalPrice(-1, true, 10) | IllegalArgumentException | E1 / F5 |
| T53 | finalPriceRejectsInvalidAge | finalPrice(121, false, 10) | IllegalArgumentException | E6 / F5 |
| T54 | finalPriceRejectsInvalidAge | finalPrice(121, true, 10) | IllegalArgumentException | E6 / F5 |
| T55 | finalPriceRejectsInvalidAge | finalPrice(122, false, 10) | IllegalArgumentException | E6 / F5 |
| T56 | finalPriceRejectsInvalidAge | finalPrice(122, true, 10) | IllegalArgumentException | E6 / F5 |
| T57 | finalPriceRejectsInvalidAge | finalPrice(2147483647, false, 10) | IllegalArgumentException | E6 / F5 |
| T58 | finalPriceRejectsInvalidAge | finalPrice(2147483647, true, 10) | IllegalArgumentException | E6 / F5 |
| T59 | finalPriceAtAgeBoundaries | finalPrice(0, true, 10) | 0 | Насны зааг / F2 / F5 |
| T60 | finalPriceAtAgeBoundaries | finalPrice(5, true, 10) | 0 | Насны зааг / F2 / F5 |
| T61 | finalPriceAtAgeBoundaries | finalPrice(6, true, 10) | 5100 | Насны зааг / F2 / F5 |
| T62 | finalPriceAtAgeBoundaries | finalPrice(17, true, 10) | 5100 | Насны зааг / F2 / F5 |
| T63 | finalPriceAtAgeBoundaries | finalPrice(18, true, 10) | 10200 | Насны зааг / F2 / F5 |
| T64 | finalPriceAtAgeBoundaries | finalPrice(64, true, 10) | 10200 | Насны зааг / F2 / F5 |
| T65 | finalPriceAtAgeBoundaries | finalPrice(65, true, 10) | 4080 | Насны зааг / F2 / F5 |
| T66 | finalPriceAtAgeBoundaries | finalPrice(120, true, 10) | 4080 | Насны зааг / F2 / F5 |
| T67 | finalPriceRejectsBothInvalidInputs | finalPrice(-1, true, 0) | IllegalArgumentException | E1 / F2 / F3 |

## 4. Тестээс хүлээх нотолгоо

- Starter-ийн тестүүд өөрчлөгдөхгүй; шинэ тестүүдийг тусдаа классад нэмнэ.
- Эхлээд шинэ тестүүдийг анхны код дээр ажиллуулж, бодит улаан гаралтыг
  `results/mvn-test-red.txt`-д хадгална.
- Унасан invocation бүрийг спецификацитай тулгаж, өөр өөр кодын байрлал дахь
  алдаануудыг README-д бүртгэнэ. Унасан тестийн тоог алдааны тоотой адилтгахгүй.
- Кодын засварыг тестээс тусдаа commit-д, алдаа тус бүрээр хийнэ.
- Засварын дараа `mvn clean verify` болон PIT ажиллуулж бодит үр дүнг хадгална.
- Mutation үе шатанд үлдсэн мутантын бодит тайланг үндэслэн нэмэлт тест сонгоно.
