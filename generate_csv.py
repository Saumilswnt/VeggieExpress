import csv
import os
import re
from pathlib import Path


IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp", ".bmp", ".gif"}


def normalize_item_name(filename: str) -> str:
	name_without_ext = os.path.splitext(filename)[0]
	# Replace separators with space
	name = re.sub(r"[\-_]+", " ", name_without_ext)
	# Remove digits
	name = re.sub(r"\d+", " ", name)
	# Collapse multiple spaces
	name = re.sub(r"\s+", " ", name).strip()
	# Capitalize words
	return " ".join(word.capitalize() for word in name.split(" ") if word)


def derive_category(item_lower: str) -> str:
	# Keyword-based categorization
	categories = {
		"Fruits": ["apple", "banana", "mango", "orange", "grapes"],
		"Vegetables": ["carrot", "onion", "tomato", "potato", "spinach"],
		"Dairy": ["milk", "butter", "cheese", "curd"],
		"Bakery": ["bread", "bun", "cake"],
		"Grains": ["rice", "wheat", "oats"],
		"Pulses": ["dal", "lentil", "beans"],
		"Snacks/Beverages": ["chips", "juice", "coke", "biscuit"],
		"Household": ["soap", "detergent", "broom"],
	}

	for category, keywords in categories.items():
		for keyword in keywords:
			if re.search(rf"\b{re.escape(keyword)}\b", item_lower):
				return category
	return "Extras"


def scan_photos_and_generate_csv(photos_dir: Path, output_csv: Path) -> int:
	if not photos_dir.exists() or not photos_dir.is_dir():
		raise FileNotFoundError(f"Photos directory not found: {photos_dir}")

	records = []
	item_id = 1

	for entry in sorted(photos_dir.iterdir()):
		if not entry.is_file():
			continue
		ext = entry.suffix.lower()
		if ext not in IMAGE_EXTENSIONS:
			continue

		item_name = normalize_item_name(entry.name)
		category = derive_category(item_name.lower())
		image_path = str(Path("Photos") / entry.name)

		records.append({
			"id": item_id,
			"item_name": item_name,
			"category": category,
			"image_path": image_path,
		})
		item_id += 1

	# Write CSV
	with output_csv.open("w", newline="", encoding="utf-8") as f:
		writer = csv.DictWriter(f, fieldnames=["id", "item_name", "category", "image_path"])
		writer.writeheader()
		for row in records:
			writer.writerow(row)

	return len(records)


def main() -> None:
	root = Path(__file__).parent
	photos_dir = root / "Photos"
	output_csv = root / "grocery_items.csv"

	try:
		count = scan_photos_and_generate_csv(photos_dir, output_csv)
		print(f"Processed {count} item(s). CSV written to: {output_csv}")
	except FileNotFoundError as e:
		print(str(e))
	except Exception as e:
		print(f"Failed to generate CSV: {e}")


if __name__ == "__main__":
	main()


