# Test photos

Real photos, used to test counting against real-world input.

- `bus.jpg`, `zidane.jpg`: Ultralytics sample images (github.com/ultralytics/assets, release v0.0.0). People-counting checks.
- `rebar-*.jpg`: test split of the "Rebar" dataset by depo-rwawy on Roboflow Universe
  (universe.roboflow.com/depo-rwawy/rebar-bixqx, version 6), CC BY 4.0. `rebar-truth.json` holds its labelled bar counts.
- `reference-int8.json`: what the shipped int8 RF-DETR Nano model gives on bus.jpg and zidane.jpg when run from Python
  with RF-DETR's own preprocessing. The Kotlin counter must match it.
