# Commander Deck Assistant

A Java-based tool that generates Commander deck skeletons using a local Magic: The Gathering card database.

## Project Overview

Building a Magic: The Gathering Commander deck can be time-consuming, especially factoring in the initial process of adding the initial cards. Many decks share a foundation — the same sorts of "staples," similar lands, and ramp packages. This project automates the initial deckbuilding process by generating a structured deck skeleton based on user constraints.

The program takes a commander's color identity and several options, then chooses eligible cards from a locally created database. It then organizes the selections into output packages and generates a matching basic land distribution.

The output/result is a starting point for deck construction, not a fully optimized nor complete 100-card deck.

## Features

- **Color identity filtering:** Only selects cards whose color identities are legal under the Commander
- **Budget constraints:** Avoids selecting cards that would exceed the chosen nonland card budget
- **Package generation:** Organizes cards into ramp, draw, removal, protection, and staple categories
- **Green ramp preference:** Allows users to prioritize green ramp cards over other options (e.g. artifact ramp)
- **Card exclusions:** Allows users to exclude specific cards by name
- **Basic lands:** Distributes 40 basic lands across the selected colors (or generates 40 Wastes for colorless decks)
- **Warnings:** Reports when the database or budget prevents a package from reaching its requested size
- **Export:** Allows the user to save the generated deck skeleton, including its summary and warnings, to `generated_deck.txt`

## How Does It Work?

1. The application loads card data from `data/cards.tsv`
2. The user specifies a commander color identity, budget, ramp preference, package sizes and excluded cards
3. The deck generator filters cards according to color identity, exclusions, and package purpose
4. Eligible cards are prioritized and selected across packages while staying within the budget
5. A basic land distribution is generated
6. The deck skeleton is displayed in the terminal and can be exported to a text file

The card database uses a tab-separated format containing each card's name, color identity, price, permanent status, mana value, and purposes.

## Technology Stack

- **Language:** Java
- **Runtime:** JDK 17+
- **Data storage:** Local TSV file (`data/cards.tsv`)
- **Libraries:** Java standard library
- **Development tools:** Visual Studio Code, Git, GitHub

No external APIs, databases, or third-party dependencies required. Card prices are static estimates stored in the local database at time of creation.

## System Architecture

The program is organized into a few components:

- `Main.java` — Entry point, user input, terminal interaction
- `Card.java` — Represents an individual card and its attributes
- `CardDatabase.java` — Loads & parses card info from the TSV file
- `DeckConfig.java` — Stores & validates the user's generation choices
- `DeckGenerator.java` — Filters and selects cards, manages package targets and budget, generates basic lands
- `Deck.java` — Stores the generated deck, card packages, land counts, and warnings
- `DeckFormatter.java` — Formats the generated deck into readable text for display and export

[System Architecture Diagram](https://lucid.app/lucidchart/a30b5927-b4c9-4a05-801f-402019d447c4/edit?viewport_loc=-846%2C-279%2C3038%2C2171%2C0_0&invitationId=inv_7982e82d-2464-45c7-9600-a97075a3c50b)

## Installation and Usage

### Requirements

- Git
- JDK 17 or later

### Clone the repository

```bash
git clone https://github.com/civilizedSUSHI/commander-deck-assistant.git
cd commander-deck-assistant
```

### Compile

```bash
mkdir out
javac -d out src/*.java
```

### Run

```bash
java -cp out Main
```

Follow the interactive prompts to configure the deck.

After generation, the application asks whether to save the output to `generated_deck.txt`.

## Example

Example configuration:

| Setting | Value |
|---|---|
| Color identity | Green |
| Nonland budget | $30 |
| Prefer green ramp | Yes |
| Ramp target | 8 |
| Draw target | 8 |
| Removal target | 8 |
| Protection target | 8 |
| Staples target | 0 |
| Exclusions | None |

Example output summary:

```text
========== DECK SKELETON SUMMARY ==========
Nonland cards: 29
Lands: 40
Total skeleton size: 69
Total estimated cost: $29.75

WARNINGS:
  - REMOVAL package: requested 8 cards, but only selected 7.
  - PROTECTION package: requested 8 cards, but only selected 6.
```

## Limitations

- Card prices are approximate static values and not live market prices
- The generator does not optimize spending to use the entire budget
- Card selection is based on package categories and not commander-specific synergies/archetypes
- Basic lands are divided evenly rather than according to mana pips
- The local card database is finite; some color identities and package combinations have limited options

## Future Improvements

- Add more cards to local database
- Improve mana-base construction using mana requirements
- Add commander-specific synergy and archetype recognition
- Add utility lands and more sophisticated land selection

## Demonstration

**Project demonstration video:** https://drive.google.com/file/d/1p_iyzkkrKPx6mOyad9-b6hXjhW_MuPMO/view?usp=sharing

## Repository

[GitHub — Commander Deck Assistant](https://github.com/civilizedSUSHI/commander-deck-assistant)

## AI Assistance and Learning

AI tools were used throughout this project for instruction. I used AI to learn new Java topics and discuss implementation approaches. The following concepts were introduced to me during this project, previously beyond my coursework:

- **Some Java language features:** Enums, constructors, accessors, encapsulation
- **Collections & data structures:** The `Set` interface, `EnumSet`, immutable collections with `Set.of()`, unmodifiable collections with `Collections.unmodifiableSet()`, defensive copying
- **Java standard library:** NIO.2 operations with `Path` and `Files`
- **File handling & data parsing:** Reading and parsing data (TSV file)

AI did not generate code; I used it to understand my particular approaches, compare alternative approaches, understand errors in my programming, and gain an understanding of new concepts.