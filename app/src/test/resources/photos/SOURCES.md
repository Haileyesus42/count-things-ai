# Test photos

Real rebar photos, used to test counting against real-world input. Nothing here is drawn or generated.

- `rebar-*.png`: lossless copies of photos from the test split of the "Rebar" dataset by depo-rwawy on Roboflow Universe
  (universe.roboflow.com/depo-rwawy/rebar-bixqx, version 6), CC BY 4.0. PNG so that Java and Python read exactly the same pixels. None of them was used in training.
- `rebar-truth.json`: real bar count per photo, as distinct labelled boxes. The dataset repeats many labels
  (rebar-high.jpg has 272 bars but 1,088 labels), so raw label counts are wrong.
- `reference-rebar.json`: what the shipped rebar model gives on these photos when run from Python with RF-DETR's
  own preprocessing, after removing duplicate boxes. The Kotlin counter must match it.
- `pipe-*.png`: lossless copies of photos from the test split of "object counter" by objcounter on Roboflow Universe
  (universe.roboflow.com/objcounter/object-counter-uxmrk, version 2), CC BY 4.0. Chosen because their labels are
  complete (checked by eye); many photos in that dataset are only partly labelled. Counts in `pipe-truth.json`.
