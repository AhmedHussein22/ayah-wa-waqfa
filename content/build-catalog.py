"""Rebuild the bundled catalog using the Tanzil Uthmani TXT with ayah numbers."""
import csv
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[1]
tanzil = Path(sys.argv[1]).read_text(encoding="utf-8-sig").splitlines()
verses = {}
for line in tanzil:
    fields = line.split("|", 2)
    if len(fields) == 3 and fields[0].isdigit() and fields[1].isdigit():
        verses[f"{fields[0]}:{fields[1]}"] = fields[2]
assert len(verses) == 6236
names = dict(line.split("|", 1) for line in (root / "content/surah-names.txt").read_text().splitlines())
reflections = [line.split("|", 1) for line in (root / "content/reflections.txt").read_text().splitlines()]
assert len(reflections) == len({key for key, _ in reflections}) == 200
resources = root / "src/main/resources"
notice = "\n".join(line for line in tanzil if line.startswith("#")) + "\n"
assert "Tanzil Project" in notice and "Attribution 3.0" in notice
with (resources / "ayahs.tsv").open("w", encoding="utf-8", newline="") as output:
    output.write(notice)
    writer = csv.writer(output, delimiter="\t", lineterminator="\n", quoting=csv.QUOTE_NONE)
    for key, reflection in reflections:
        assert reflection.strip()
        writer.writerow((key, names[key.split(":")[0]], verses[key], reflection))
