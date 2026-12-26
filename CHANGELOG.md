# Changelog

## 1.0.0 (December 2026)

First release.

- Checks Sri Lankan mobile and fixed phone numbers and gives one standard form, such as `+94710000000`
- Checks old and new NIC numbers, and reads the birth date and gender coded in them
- Gives a plain-English reason for every refused number
- Gives notes where a rule is uncertain or a check was not made
- Never keeps, logs or repeats a refused value, and hides accepted numbers in `toString`
- A window for trying it with a double-click, which shows the birthday, the gender and how each part of the number is read
- No runtime dependencies
