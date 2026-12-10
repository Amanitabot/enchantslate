# Copyright (c) 2026 Amanitabot
# SPDX-License-Identifier: MIT
"""Generate the repetitive slate resources.

Run from the project root:
    python tools/generate_slate_assets.py

Models, recipes and the recipe advancement are rewritten. Textures are only created when
missing, so hand-drawn art is never overwritten.
"""

from __future__ import annotations

import gzip
import json
import struct
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
MODID = "enchantslate"
ASSETS = ROOT / "src/main/resources/assets" / MODID
DATA = ROOT / "src/main/resources/data" / MODID
TEXTURE_SIZE = 16

# id, base ingredient (item id or #tag), English name, Chinese name
SLATES = [
    ("ocean", "#enchantslate:living_coral_blocks", "Ocean Slate", "海洋石板"),
    ("utility", "minecraft:redstone_block", "Utility Slate", "功能石板"),
    ("projectile", "minecraft:smooth_stone", "Projectile Slate", "弹射石板"),
    ("impact", "minecraft:andesite", "Impact Slate", "冲击石板"),
    ("stability", "minecraft:cobbled_deepslate", "Stability Slate", "稳定石板"),
    ("sharpness", "minecraft:quartz_block", "Sharpness Slate", "锋锐石板"),
    ("exorcism", "minecraft:calcite", "Exorcism Slate", "驱邪石板"),
    ("agility", "minecraft:diorite", "Agility Slate", "敏捷石板"),
    ("fire", "minecraft:netherrack", "Fire Slate", "火焰石板"),
    ("looting", "minecraft:lapis_lazuli", "Looting Slate", "掠夺石板"),
]


def write_json(path: Path, value: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def ingredient(value: str) -> str:
    # 26.1's Ingredient codec uses strings: "minecraft:item" or "#namespace:tag".
    return value


def _nbt_string(value: str) -> bytes:
    encoded = value.encode("utf-8")
    return struct.pack(">H", len(encoded)) + encoded


def _nbt_named(tag_type: int, name: str, payload: bytes) -> bytes:
    return bytes([tag_type]) + _nbt_string(name) + payload


def _nbt_int(value: int) -> bytes:
    return struct.pack(">i", value)


def _nbt_list(element_type: int, payloads: list[bytes]) -> bytes:
    return bytes([element_type]) + _nbt_int(len(payloads)) + b"".join(payloads)


def _nbt_compound(fields: bytes) -> bytes:
    return fields + b"\x00"


def write_empty_structure() -> None:
    """A 1x1x1 air structure for the GameTestServer smoke tests."""
    palette_entry = _nbt_compound(_nbt_named(8, "Name", _nbt_string("minecraft:air")))
    root = _nbt_compound(
        _nbt_named(3, "DataVersion", _nbt_int(3955))
        + _nbt_named(9, "size", _nbt_list(3, [_nbt_int(1), _nbt_int(1), _nbt_int(1)]))
        + _nbt_named(9, "palette", _nbt_list(10, [palette_entry]))
        + _nbt_named(9, "blocks", _nbt_list(10, []))
        + _nbt_named(9, "entities", _nbt_list(10, []))
    )
    path = DATA / "structure/empty.nbt"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(gzip.compress(b"\x0a" + _nbt_string("") + root, mtime=0))


def main() -> None:
    recipe_ids = []
    for slate_id, material, _en, _zh in SLATES:
        item_id = f"{slate_id}_slate"

        write_json(
            ASSETS / "models/item" / f"{item_id}.json",
            {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"{MODID}:item/{item_id}"},
            },
        )
        write_json(
            ASSETS / "items" / f"{item_id}.json",
            {
                "model": {
                    "type": "minecraft:model",
                    "model": f"{MODID}:item/{item_id}",
                }
            },
        )

        write_json(
            DATA / "recipe" / f"{item_id}.json",
            {
                "type": "minecraft:crafting_shapeless",
                "category": "misc",
                "group": "enchantslate_slates",
                "ingredients": [
                    ingredient(material),
                    "minecraft:gold_ingot",
                    "minecraft:gold_ingot",
                    "minecraft:gold_ingot",
                    "minecraft:lapis_lazuli",
                ],
                "result": {"count": 1, "id": f"{MODID}:{item_id}"},
            },
        )
        recipe_ids.append(f"{MODID}:{item_id}")

        texture = ASSETS / "textures/item" / f"{item_id}.png"
        if not texture.exists():
            texture.parent.mkdir(parents=True, exist_ok=True)
            Image.new("RGBA", (TEXTURE_SIZE, TEXTURE_SIZE), (0, 0, 0, 0)).save(texture)

    write_json(
        DATA / "tags/item/living_coral_blocks.json",
        {
            "values": [
                "minecraft:tube_coral_block",
                "minecraft:brain_coral_block",
                "minecraft:bubble_coral_block",
                "minecraft:fire_coral_block",
                "minecraft:horn_coral_block",
            ]
        },
    )

    write_json(
        DATA / "advancement/recipes/misc/slates.json",
        {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_gold_ingot": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": "minecraft:gold_ingot"}]},
                }
            },
            "requirements": [["has_gold_ingot"]],
            "rewards": {"recipes": recipe_ids},
        },
    )

    write_empty_structure()


if __name__ == "__main__":
    main()
