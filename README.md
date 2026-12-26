# Sri Lanka Validators

[![Tests](https://github.com/d-keshara/sri-lanka-validators/actions/workflows/tests.yml/badge.svg)](https://github.com/d-keshara/sri-lanka-validators/actions/workflows/tests.yml)

A small Java library that checks the format of Sri Lankan phone numbers and National Identity Card (NIC) numbers, and says in plain English why a number is refused.

- Mobile and fixed phone numbers, changed to one standard form such as `+94710000000`
- Old NIC numbers (9 digits and a letter) and new ones (12 digits)
- The birth date and gender coded in a NIC number
- Rules taken from [official sources](docs/how-it-works.md#where-the-rules-come-from), with a note where a rule is uncertain
- No runtime dependencies

> **A correct format does not prove that a number is real, active or belongs to anyone.** Never use this library to prove who a person is or how old they are.

## Example

Every number here is made up.

```java
CheckResult<PhoneNumber> phone = PhoneNumber.check("071 000 0000");
phone.value().ifPresent(number -> System.out.println(number.international()));
// +94710000000

CheckResult<NicNumber> nic = NicNumber.check("904000000V");
nic.problem().ifPresent(problem -> System.out.println(problem.message()));
// The three digits after the year are not a possible day. They must be 001 to 366, or 501 to 866.
```

## Try it

You need a [Java JDK](https://adoptium.net/), version 17 or newer.

1. On GitHub, choose **Code > Download ZIP** and extract it.
2. Double-click `Try It.bat`.
3. Choose a made-up sample, or type a number and press Enter. The window sees whether it is a phone or NIC number.

For a NIC number, the window shows the birthday, the gender and how each part of the number is read.

On Linux or macOS, use the [two commands in the manual](docs/manual.md#4-quick-start).

## Use it in a project

The library is not on Maven Central. Build it and put it in your local Maven folder:

```text
.\mvnw.cmd install
```

On Linux or macOS, use `sh mvnw install`. Then add this to your `pom.xml`:

```xml
<dependency>
    <groupId>com.dkezara</groupId>
    <artifactId>sri-lanka-validators</artifactId>
    <version>1.0.0</version>
</dependency>
```

You can also use the JAR file from the `target` folder.

## What it checks

| Number | Accepted | Refused, with a reason |
|---|---|---|
| Phone | `0...`, `+94...`, `94...` and `0094...`, with spaces, hyphens or brackets | Wrong length, unknown area code, another country, short codes, special codes such as 0800 |
| NIC | Both formats, with spaces or hyphens. A new number can be written with or without V or X. | Wrong length or letter, impossible day, year before 1900 or in the future |
| Both | | Empty or very long text, hidden characters, digits from other scripts |

## Privacy

NIC and phone numbers are personal data under Sri Lanka's [Personal Data Protection Act No. 9 of 2022](https://www.parliament.lk/uploads/acts/gbills/english/6242.pdf). A NIC number also gives away a birth date and a gender.

The library does not save, send or log anything. Refused text is not kept, and messages never contain it. `toString()` hides accepted numbers, so a careless log line does not leak them. What your own code does with the numbers is up to you.

## Limitations

- **Format only.** It does not contact an operator or the Department for Registration of Persons (DRP). Only they can confirm a number.
- **It does not name the operator.** A code such as 077 shows who first received the range. With number portability, a person can keep the number and change the operator.
- **The phone plan is old.** The numbering plan we found on the regulator's website was revised in October 2009. It gives the whole 07 range to mobile phones, so all 07 codes are accepted. 073 and 079 get a note because we found no sign of their use.
- **The NIC check digit is only a note.** The published formula comes from a draft government standard, not from the DRP, and does not cover everyone.
- **Birth dates can be one day out.** We found no official rule for counting days after February in a normal year.
- **Old NIC numbers are read as 19xx.** This follows the DRP's own rule for changing them to 12 digits.
- It does not check short codes, special service numbers, passports or driving licences.

For phone numbers from many countries, use Google's [libphonenumber](https://github.com/google/libphonenumber). It is far better known, tested and updated often. This library is for small projects that need only local formats, clear reasons and code that is short enough to read.

## Documentation

- [User manual](docs/manual.md): every method, reason and note, and troubleshooting
- [How it works](docs/how-it-works.md): the rules, their sources and the design
- [Changelog](CHANGELOG.md)

## Tests

```text
.\mvnw.cmd test
```

The 166 tests cover every area code, every birth year and day, leap years, impossible days, damaged and hostile text, 200,000 random inputs and the promise not to leak numbers. They run on Windows and Linux with Java 17 and 21.

## Author and licence

Made by [Dhananjana Keshara (D. Kezara)](https://github.com/d-keshara). Released under the [MIT License](LICENSE).
