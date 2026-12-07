
import csv
import random
from pathlib import Path

random.seed(42)

output = Path(__file__).resolve().parent.parent / "inventory_messy.csv"

products = [
    ("SKU1001", "Industrial Bolt"),
    ("SKU1002", "Steel Washer"),
    ("SKU1003", "Copper Wire"),
    ("SKU1004", "Safety Gloves"),
    ("SKU1005", "Electric Motor"),
    ("SKU1006", "Hydraulic Pump"),
    ("SKU1007", "Steel Pipe"),
    ("SKU1008", "Bearing Set"),
    ("SKU1009", "Power Cable"),
    ("SKU1010", "Pressure Valve"),
]

rows = []

for i in range(500):
    sku, name = random.choice(products)

    quantity = str(random.randint(1, 100))

    # Intentionally introduce messy data.
    if i % 17 == 0:
        sku = ""
    elif i % 19 == 0:
        quantity = str(-random.randint(1, 20))
    elif i % 13 == 0:
        quantity = f"{random.randint(1, 50)} pcs"
    elif i % 23 == 0:
        quantity = "ten"

    # Duplicate records are deliberately retained.
    if i % 7 == 0:
        sku = "SKU1001"

    rows.append({
        "sku": sku,
        "product_name": name,
        "quantity": quantity
    })

with output.open("w", newline="", encoding="utf-8") as file:
    writer = csv.DictWriter(
        file,
        fieldnames=["sku", "product_name", "quantity"]
    )
    writer.writeheader()
    writer.writerows(rows)

print(f"Generated {len(rows)} inventory records.")
print(f"Saved to: {output}")
