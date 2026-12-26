# Sri Lanka Validators: User Manual

| | |
|---|---|
| **Version** | 1.0.0 |
| **Date** | December 2026 |
| **Author** | Dhananjana Keshara (D. Kezara) |
| **Repository** | [github.com/d-keshara/sri-lanka-validators](https://github.com/d-keshara/sri-lanka-validators) |
| **Licence** | MIT |

## Contents

1. [What the library does](#1-what-the-library-does)
2. [Requirements](#2-requirements)
3. [Installation](#3-installation)
4. [Quick start](#4-quick-start)
5. [Reading the results](#5-reading-the-results)
6. [Main tasks](#6-main-tasks)
7. [Reference](#7-reference)
8. [Troubleshooting](#8-troubleshooting)
9. [Privacy and limits](#9-privacy-and-limits)
10. [Updating and removing](#10-updating-and-removing)
11. [Support](#11-support)

Every number in this manual is made up.

## 1. What the library does

It checks whether a Sri Lankan phone number or NIC number is written in a correct format. If not, it gives the reason.

It does not check whether the number is real, active or belongs to anyone.

## 2. Requirements

| Item | Needed |
|---|---|
| Java | A JDK, version 17 or newer |
| Internet | To download the library, and for the first build. Maven then downloads itself, its plugins and JUnit. |
| Other software | None. The library has no runtime dependencies. |

## 3. Installation

**To try it,** open the [repository](https://github.com/d-keshara/sri-lanka-validators), choose **Code > Download ZIP** and extract it.

**To use it in a Maven project,** open a terminal in the folder and run:

```text
.\mvnw.cmd install
```

On Linux or macOS, use `sh mvnw install`. This runs the tests and puts the library in your local Maven folder. Then add it to your `pom.xml`:

```xml
<dependency>
    <groupId>com.dkezara</groupId>
    <artifactId>sri-lanka-validators</artifactId>
    <version>1.0.0</version>
</dependency>
```

**Without Maven,** add `target/sri-lanka-validators-1.0.0.jar` to your project after the build.

## 4. Quick start

**In the window:** double-click `Try It.bat`. Choose a sample, or type a number and press Enter. The window selects **Phone number** or **NIC number** for you when the text is clear. If it is not, choose the kind yourself. A second black window stays open behind it. Closing either one ends the tool.

For a NIC number, the window shows:

- **Birthday** and **Gender**, as coded in the number
- **How the number is read**, with each part and what it means. For the made-up number `199053200009`, 532 is more than 500, so the gender is female. 532 - 500 = 32, and day 32 is 1 February.
- **Please note**, when something is uncertain or was not checked

On Linux or macOS, run these in the project folder:

```text
javac -d target/try-it src/main/java/com/dkezara/lkvalidators/*.java try-it/TryIt.java
java -cp target/try-it TryIt
```

**In code:**

```java
import com.dkezara.lkvalidators.CheckResult;
import com.dkezara.lkvalidators.PhoneNumber;

public class Example {
    public static void main(String[] args) {
        CheckResult<PhoneNumber> result = PhoneNumber.check("071 000 0000");
        if (result.isAccepted()) {
            System.out.println(result.value().orElseThrow().international());
        } else {
            System.out.println(result.problem().orElseThrow().message());
        }
    }
}
```

It prints `+94710000000`.

## 5. Reading the results

| Result | Meaning |
|---|---|
| **The format is right** (`isAccepted()` is true) | The number follows the rules. It may still not exist or may belong to someone else. |
| **Not a correct phone number** or **NIC number** (`isAccepted()` is false) | One rule was not met. Only the first problem is given. |
| **Note** (`notes()`) | The number is accepted, but there is something to know, such as a check that was not made. |
| **Not checked yet** (window only) | You changed the text. Press Enter to check it. |

## 6. Main tasks

### Store phone numbers in one form

`0710000000`, `+94 71 000 0000` and `0094710000000` are the same number. Store `international()`, so that you can compare and search. Two `PhoneNumber` objects for the same number are equal.

### Accept only mobile numbers

```java
boolean mobile = result.value()
        .filter(number -> number.kind() == PhoneNumber.Kind.MOBILE)
        .isPresent();
```

### Compare old and new NIC numbers

`twelveDigits()` changes an old number to the new form. `900010001V` becomes `199000100001`, and the two objects are equal.

Some people get a completely different number, for example after becoming a dual citizen. The library cannot know this.

### Help a person find a typing mistake

```java
if (nic.notes().contains(Note.CHECK_DIGIT_DIFFERS)) {
    // Ask the person to compare the number with the card. Do not refuse it.
}
```

### Use the birth date

`birthDate()` is a help for filling in a form, not proof of age. It can be empty or one day out, so look at `notes()` and let the person correct it. Ask yourself first whether you need the NIC number at all.

## 7. Reference

### Methods

| Method | Gives |
|---|---|
| `PhoneNumber.check(text)` | A `CheckResult<PhoneNumber>` |
| `NicNumber.check(text)` | A `CheckResult<NicNumber>` |
| `NicNumber.check(text, today)` | The same, with your own date for today. For tests. |
| `CheckResult.isAccepted()` | `true` when the format is right |
| `CheckResult.value()` | The number, or empty |
| `CheckResult.problem()` | The problem, or empty |
| `PhoneNumber.kind()` | `MOBILE` or `FIXED` |
| `PhoneNumber.area()` | The area of a fixed number, such as Kandy, or empty |
| `PhoneNumber.international()` | `+94` and 9 digits |
| `PhoneNumber.local()` | `0` and 9 digits |
| `NicNumber.format()` | `OLD` or `NEW` |
| `NicNumber.twelveDigits()` | The 12-digit form |
| `NicNumber.birthYear()` | The four-digit year |
| `NicNumber.birthDate()` | The date, or empty |
| `NicNumber.gender()` | `MALE` or `FEMALE`, as coded in the number |
| `notes()` on both numbers | A list of notes, often empty |
| `message()` on a problem or note | The text in plain English |

`check` accepts any text, also `null`, and does not throw an exception because of it.

### Problems

| Problem | When |
|---|---|
| `EMPTY` | Nothing, or only spaces and hyphens |
| `TOO_LONG` | More than 40 characters, counting spaces |
| `OTHER_DIGITS` | Digits from another script, such as Arabic digits |
| `CHARACTER_NOT_ALLOWED` | Anything else that does not belong, such as a dot, a new line or a hidden character |
| `PHONE_START` | It does not start with 0 or 94 |
| `PHONE_OTHER_COUNTRY` | It has another country code |
| `PHONE_ZERO_AFTER_COUNTRY_CODE` | `+940...` or `+94 (0)...` |
| `PHONE_SHORT_CODE` | 3 to 5 digits starting with 1, such as 119 |
| `PHONE_TOO_SHORT`, `PHONE_TOO_MANY_DIGITS` | The wrong number of digits |
| `PHONE_SPECIAL_CODE` | 012, 017, 019, 060, 080 and 082 to 089 |
| `PHONE_UNKNOWN_CODE` | Not a mobile code or an area code in the plan |
| `NIC_LENGTH` | Not 12 digits with or without a letter, and not 9 digits and a letter |
| `NIC_LETTER_MISSING` | 9 digits only |
| `NIC_LETTER` | A letter other than V or X |
| `NIC_YEAR` | A birth year before 1900 or after this year |
| `NIC_DAY` | A day other than 001 to 366 or 501 to 866 |
| `NIC_FUTURE_DATE` | A birth date later this year |

### Notes

| Note | When |
|---|---|
| `MOBILE_CODE_NOT_CONFIRMED` | 073 and 079. We found no sign of their use. |
| `LETTER_NOT_NEEDED` | A new number was written with V or X. It is accepted, and `twelveDigits()` leaves the letter out. |
| `CHECK_DIGIT_DIFFERS` | The last digit does not fit the published formula |
| `CHECK_DIGIT_NOT_CHECKED` | Birth years from 2000, and numbers for which the formula gives no single digit |
| `BIRTH_DATE_UNCERTAIN` | Most days after February in a normal year. The date may be one day later. |
| `BIRTH_DATE_UNKNOWN` | Day 60 or 560 in a normal year |

[How it works](how-it-works.md) gives the source of each rule.

## 8. Troubleshooting

| Problem | What to do |
|---|---|
| "The Java compiler was not found" | Install a JDK, version 17 or newer. A JRE is not enough. Then open the file again. |
| "Some files are missing" | Extract the whole ZIP. The tool does not work from inside it. |
| "release version 17 not supported" | Your JDK is too old. Install version 17 or newer. |
| Windows warns about `Try It.bat` | Windows does this for downloaded files. Open the file in Notepad to read it, and run it only if you are happy with it. |
| `mvnw.cmd` cannot find Java | Set `JAVA_HOME` to the folder of your JDK. |
| The first build is slow or fails | It needs the internet to download Maven, its plugins and JUnit. |
| A pasted number has a character you cannot see | Phones and contact lists can add hidden characters. Type the number instead. |
| A NIC number is refused as a phone number | Choose **NIC number** and check it again. |
| A real number is refused | Read the reason. The plan may have changed since 2009. Please report the code, but not the number. |

## 9. Privacy and limits

- The library works on your computer. It saves, sends and logs nothing.
- Refused text is not kept, and no message contains it. `toString()` never shows a number.
- `international()`, `local()` and `twelveDigits()` give the full number. Do not write them to logs.
- NIC and phone numbers are personal data. Collect them only if you need them, say why, protect them, and delete them when you no longer need them.
- A NIC number is not a password. Many people and offices know it.
- The [README](../README.md#limitations) lists the known limits.

## 10. Updating and removing

**Update:** download the new ZIP, build it again and change the version in your `pom.xml`. See the [changelog](../CHANGELOG.md).

**Remove:** take the dependency out of your `pom.xml`, delete the project folder, and delete `com/dkezara/sri-lanka-validators` from your local Maven folder (`.m2/repository` in your user folder).

## 11. Support

Open an [issue on GitHub](https://github.com/d-keshara/sri-lanka-validators/issues) with the version, your Java version and what you expected.

**Do not post a real NIC or phone number.** Use a made-up one with zeros.

---

Written by **Dhananjana Keshara (D. Kezara)** · [GitHub](https://github.com/d-keshara) · [Portfolio](https://portfolio.dkezara.com)
