#!/usr/bin/env python3

import json
import glob
import gzip
import sqlite3
import os
from argparse import ArgumentParser
from os.path import join, dirname, abspath

class _Table:
    @classmethod
    def create_table(cls, conn):
        for ddl in cls.DDL:
            conn.execute(ddl)


class Card(_Table):
    DDL = ("""
    CREATE TABLE Card (
        pk INTEGER PRIMARY KEY NOT NULL, id TEXT NOT NULL, canonicalId TEXT,
        title TEXT NOT NULL, deck TEXT NOT NULL, type TEXT NOT NULL, rank TEXT,
        zodiacSign TEXT, zodiacAnimal TEXT, bunnyRequirement TEXT , dice TEXT,
        symbols TEXT, pawn TEXT, weaponLevel TEXT,
        cabbage INTEGER NOT NULL, radish INTEGER NOT NULL,
        water INTEGER NOT NULL, milk INTEGER NOT NULL, psi TEXT,
        specialSeries TEXT, bundergroundStop INTEGER, bundergroundLine TEXT,
        FOREIGN KEY(canonicalId) REFERENCES Card(id)
    );
    """,
    """
    CREATE UNIQUE INDEX index_Card_id ON Card(id);
    """,
    """
    CREATE INDEX index_Card_canonicalId ON Card(canonicalId);
    """,
    )

    INSERT_STMT = """
    INSERT INTO Card (
        pk, id, canonicalId, title, deck, type, rank, zodiacSign, zodiacAnimal, bunnyRequirement,
        dice, symbols, pawn, weaponLevel, cabbage, radish, water, milk, psi, specialSeries, bundergroundStop, bundergroundLine
    ) VALUES (
        :pk, :id, :canonicalId, :title, :deck, :type, :rank, :zodiacSign,
        :zodiacAnimal, :bunnyRequirement, :dice, :symbols, :pawn, :weaponLevel,
        :cabbage, :radish, :water, :milk, :psi, :specialSeries, :bundergroundStop, :bundergroundLine
    );
    """

    def __init__(self, pk, **kwargs):
        self.pk = pk
        self.id = kwargs.get('id')
        self.canonicalId = kwargs.get('canonicalId')
        self.title = kwargs.get('title')
        self.deck = kwargs.get('deck')
        self.type = kwargs.get('type')
        self.rank = kwargs.get('rank')
        self.zodiacSign = kwargs.get('zodiacSign')
        self.zodiacAnimal = kwargs.get('zodiacAnimal')
        self.bunnyRequirement = kwargs.get('bunnyRequirement')
        dice = kwargs.get('dice', [])
        self.dice = ','.join(dice) or None
        symbols = kwargs.get('symbols', [])
        self.symbols = ','.join(symbols) or None
        self.pawn = kwargs.get('pawn')
        self.weaponLevel = kwargs.get('weaponLevel')
        self.cabbage = kwargs.get('cabbage', 0)
        self.radish = kwargs.get('radish', 0)
        self.water = kwargs.get('water', 0)
        self.milk = kwargs.get('milk', 0)
        self.psi = kwargs.get('psi')
        self.specialSeries = kwargs.get('specialSeries')
        self.bundergroundStop = kwargs.get('bundergroundStop')
        self.bundergroundLine = kwargs.get('bundergroundLine')

    def insert(self, conn):
        conn.execute(self.INSERT_STMT, self.__dict__)


class Rule(_Table):
    DDL = ("""
    CREATE TABLE Rule (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        title TEXT NOT NULL,
        text TEXT NOT NULL,
        cardPk INTEGER NOT NULL,
        FOREIGN KEY(cardPk) REFERENCES Card(pk) ON DELETE CASCADE
    );
    """,
    """
    CREATE INDEX index_Rule_cardPk ON Rule(cardPk)
    """,
    )

    INSERT_STMT = """
    INSERT INTO Rule (
        cardPk, title, text
    ) VALUES (
        :cardPk, :title, :text
    );
    """

    def __init__(self, cardPk, **kwargs):
        self.cardPk = cardPk
        self.title = kwargs['title']
        self.text = kwargs['text']

    def insert(self, conn):
        conn.execute(self.INSERT_STMT, self.__dict__)


class CardFts(_Table):
    DDL = (
    """
    CREATE VIRTUAL TABLE IF NOT EXISTS CardFts USING FTS4(id, title, content=`Card`)
    """,
    """
    INSERT INTO CardFts(CardFts) VALUES ('rebuild')
    """
    )

class RuleFts(_Table):
    DDL = (
    """
    CREATE VIRTUAL TABLE IF NOT EXISTS RuleFts USING FTS4(title, text, content=`Rule`)
    """,
    """
    INSERT INTO RuleFts(RuleFts) VALUES ('rebuild')
    """
    )


ROOT_DIR = abspath(join(dirname(__file__), '..'))
SRC_DIR = join(ROOT_DIR, 'bunnies/src/main')
ASSETS_DIR = join(SRC_DIR, 'assets')

parser = ArgumentParser(description='Generate the card catalog and its FTS indexes.')
parser.add_argument('--output', help='write a SQLite file without updating the legacy Android asset')
output = parser.parse_args().output

JSON_FILES = join(ROOT_DIR, 'database/*.json')
DB_FILE = abspath(output) if output else join(ROOT_DIR, 'database/db.sqlite3')
DB_GZ_FOLDER = join(ASSETS_DIR, 'databases')
DB_GZ_FILE = join(DB_GZ_FOLDER, 'db.sqlite3.gz')

cards_data = []
decks = sorted(list(glob.glob(JSON_FILES)))
for deck in decks:
    with open(deck, 'rb') as fp:
        try:
            data = json.load(fp)
        except Exception as e:
            raise Exception("Unable to load %s" % deck, e)
    cards_data.extend(data)

os.makedirs(dirname(DB_FILE), exist_ok=True)
try:
    os.remove(DB_FILE)
except FileNotFoundError:
    pass

conn = sqlite3.connect(DB_FILE)
Card.create_table(conn)
Rule.create_table(conn)
conn.commit()

for pk, card_json in enumerate(cards_data):
    try:
        selectedCard = Card(pk + 1, **card_json)
        selectedCard.insert(conn)
    except (sqlite3.Error, TypeError) as e:
        raise RuntimeError("Unable to insert card {!r}".format(card_json.get('id'))) from e

    for rule_json in card_json.get('rules', []):
        rule = Rule(selectedCard.pk, **rule_json)
        rule.insert(conn)
conn.commit()

CardFts.create_table(conn)
RuleFts.create_table(conn)
conn.commit()

conn.execute("pragma user_version = 1")
conn.execute("pragma foreign_keys = 1")
conn.commit()
conn.close()

if output:
    print(DB_FILE)
else:
    os.makedirs(DB_GZ_FOLDER, exist_ok=True)
    with open(DB_FILE, 'rb') as orig_file:
        with gzip.open(DB_GZ_FILE, 'wb') as zipped_file:
            zipped_file.writelines(orig_file)
    print(DB_GZ_FILE)
