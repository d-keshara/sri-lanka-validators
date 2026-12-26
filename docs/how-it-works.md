# How it works

```text
src/main/java/com/dkezara/lkvalidators/
  PhoneNumber.java   the phone rules
  NicNumber.java     the NIC rules
  CheckResult.java   an accepted number or a problem
  Problem.java       every reason for refusing, in plain English
  Note.java          things to know about an accepted number
  Text.java          checks shared by both
src/test/            run with Maven
try-it/TryIt.java    the window, which is not part of the library
```

Both checks work in the same order:

```text
text -> length and characters -> remove spaces and hyphens -> length and codes -> CheckResult
```

## Where the rules come from

Last checked on 26 December 2026.

### Phone numbers

| Rule | Source | Certain? |
|---|---|---|
| 0, a 2-digit code and 7 more digits | TRCSL numbering plan, section 2.1.2 | Yes |
| 07 codes are for mobile phones | TRCSL numbering plan, section 2.1.4 | Yes |
| The 29 area codes | TRCSL numbering plan, Annex 1 | Yes, for 2009. The text of the plan speaks of 33 areas, but Annex 1 lists 29. |
| 012, 017, 019 and 060 are special | TRCSL numbering plan, Annex 1 | Yes, for 2009 |
| 08 service codes such as 0800 | TRCSL numbering plan, section 2.5 | Yes, for 2009 |
| Which 07 codes are in use today | No official list found | **No.** 073 and 079 get a note. |

The [numbering plan](http://www.trc.gov.lk/content/files/numbering/numberingmanual.pdf) of the Telecommunications Regulatory Commission of Sri Lanka (TRCSL) was revised on 22 October 2009. We found no newer one.

The library never names an operator. In August 2026 the government [told Parliament](https://www.newswire.lk/2026/08/06/number-portability-major-update-announced/) that number portability will go ahead. Once people can keep a number and change the operator, the code no longer shows who the operator is.

### NIC numbers

| Rule | Source | Certain? |
|---|---|---|
| New numbers have 12 digits and no letter | DRP website | Yes. Many people still add V or X, so we accept it with a note. |
| Old to new: put 19 in front, add a 0 before the last four digits, remove the letter | DRP website | Yes |
| Old numbers are year, day, serial number, check digit and a letter | LIFe discussion paper | Yes |
| 500 is added to the day for women | LIFe discussion paper | Yes |
| Old numbers end with V or X | DRP website | Yes |
| Days run from 001 to 366 | Follows from "day of the year" | Yes |
| Days are counted as if every year had a 29 February | A converter on a [district government site](https://apps.matale.dist.gov.lk/officetools/nic-converter/index.html) | **No.** No DRP rule found. |
| The check digit formula | LIFe standard, draft version 0.10 | **No.** See below. |
| Years before 1900 are refused | Our own choice | It is a choice, not a rule |

- The [DRP website](https://drp.gov.lk/en/faq.php) is the site of the Department for Registration of Persons, which issues the cards.
- LIFe, the Lanka Interoperability Framework, is a set of government data standards. It has a [discussion paper](https://life.gov.lk/index.php?option=com_content&view=article&id=13:discussion-paper-on-slin&Itemid=127&catid=10&lang=en) on the number and a [page with the formula](https://life.gov.lk/index.php?Itemid=101&id=10&lang=en&option=com_content&view=category).

## The check digit

A check digit is worked out from the other digits, so it catches many typing mistakes. The LIFe page gives this formula for the first 11 digits of the 12-digit form:

```text
11 - (N1*8 + N2*4 + N3*3 + N4*2 + N5*7 + N6*6 + N7*5 + N8*7 + N9*4 + N10*3 + N11*2) % 11
```

For the made-up number 1990 001 0000, the sum is 8 + 36 + 27 + 0 + 0 + 0 + 5 = 76. The remainder after dividing by 11 is 10, so the check digit is 11 - 10 = 1.

We do not refuse a number because of this digit, for four reasons:

1. The formula is in a draft, not in a rule from the DRP.
2. It fits both sample numbers on the LIFe site, but not the sample on the DRP website. That sample may be invented.
3. It is written for people born in 19yy. Nothing says what is used for later years.
4. It can give 10 or 11, which do not fit in one digit, and the page does not say what happens then.

Refusing a real person is worse than missing a typing mistake. So a difference gives a note, and a check that was not made is always reported as not made.

## Birth dates

The three digits are the day of the year. In a leap year this is simple: day 60 is 29 February and day 61 is 1 March.

In a normal year there are two ways to count. If 29 February always keeps its place, 1 March is day 61. If not, it is day 60. Common practice is the first way, but we found no official rule. So the library:

- counts the first way, and adds a note that the date may be one day later
- gives no date for day 60 of a normal year, and adds a note

Days 1 to 59 and all leap years are the same both ways, so they get no note.

"Today" is the date in Sri Lanka, not on the server. A test can pass its own date.

## Safety decisions

| Decision | Reason |
|---|---|
| Text over 40 characters is refused first | Very long text costs almost nothing, and a test uses five million characters |
| No regular expressions | Some patterns become very slow on hostile text. Simple loops cannot. |
| Only the digits 0 to 9 count | Java's `Character.isDigit` and `Integer.parseInt` also accept digits from other scripts, so two systems could read one number differently |
| Unknown characters are refused, not removed | Removing them could turn a wrong number into a different right one |
| `check` never throws because of the text, also for null | Bad input is normal. A crash is not a good answer. |
| Messages are fixed text | They cannot contain the number or carry an attack into a log or page |
| `toString` hides the number | People log objects by mistake |
| The constructors are private | You cannot have a `PhoneNumber` or `NicNumber` that was not checked |

Accepted numbers must stay in memory so that you can use them. `hashCode` is made from the number, so do not log it either.

## Why a result and not true or false

`true` or `false` cannot say why. An exception is easy to forget and can put the value in a log. `CheckResult` has either a value or a problem, so the calling code must look at which one it has.

## Changing a rule

Area codes are in `AREAS` in `PhoneNumber.java`. Every reason is in `Problem.java`. Change the rule, the tests and the source table above together.
