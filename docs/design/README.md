# Storage Finder icon

A purple chest and a brass magnifier, drawn separately at each optical size. The lighter lid, dark seam, latch and ring carry the meaning even without color. The name stays in the UI and does not appear in the icon.

| 16 px | 32 px |
| :---: | :---: |
| ![Chest and magnifier, small size](../media/icon-16.png) | ![Chest and magnifier, standard size](../media/icon-32.png) |

The 16 px master simplifies the seams, latch and rim rather than scaling the larger drawing. Fabric uses the 128 px export; the root PNG is the 192 px catalog export. Both use nearest-neighbor expansion from the 32 px master. Do not add text or an outer tile.

With Pillow installed, use `python -B docs/design/make_icon.py --check` to compare all four PNGs against their pixel masters. Omit `--check` to generate them.

In the search GUI, the selection has a bright outline and left rail, active rows show a check and pinned rows have a pin label, and the buttons, item quantities and empty results are written out. The product icon does not replace those labels.
