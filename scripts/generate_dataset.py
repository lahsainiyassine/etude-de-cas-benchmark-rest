#!/usr/bin/env python3
"""
Générateur de jeu de données CSV pour le benchmark REST :
- 2 000 catégories
- 100 000 items (~50 items / catégorie)
- Payloads JSON Light (1 KB) et Heavy (5 KB) pour JMeter
"""
import csv
import json
import os
import random

OUT_DIR = os.path.join(os.path.dirname(__file__), "..", "jmeter", "data")
os.makedirs(OUT_DIR, exist_ok=True)

NUM_CATEGORIES = 2000
NUM_ITEMS = 100000

with open(os.path.join(OUT_DIR, "categories.csv"), "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["id", "code", "name"])
    for i in range(1, NUM_CATEGORIES + 1):
        w.writerow([i, f"CAT-{i:04d}", f"Category {i}"])

with open(os.path.join(OUT_DIR, "items.csv"), "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["id", "sku", "name", "price", "stock", "categoryId"])
    for i in range(1, NUM_ITEMS + 1):
        cat_id = ((i - 1) % NUM_CATEGORIES) + 1
        w.writerow([i, f"SKU-{i:06d}", f"Item {i}", f"{random.uniform(5, 500):.2f}", random.randint(0, 1000), cat_id])

light_desc = "X" * 850
heavy_desc = "Y" * 4850

with open(os.path.join(OUT_DIR, "payload_light_1kb.json"), "w", encoding="utf-8") as f:
    json.dump({"sku": "SKU-BENCH-1K", "name": light_desc, "price": 99.95, "stock": 25, "categoryId": 1}, f)

with open(os.path.join(OUT_DIR, "payload_heavy_5kb.json"), "w", encoding="utf-8") as f:
    json.dump({"sku": "SKU-BENCH-5K", "name": heavy_desc, "price": 199.95, "stock": 50, "categoryId": 1}, f)

print(f"Generated {NUM_CATEGORIES} categories, {NUM_ITEMS} items, and 1KB/5KB JSON payloads in {OUT_DIR}")
