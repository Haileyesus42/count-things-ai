# Training on Kaggle from your laptop

Each job trains an RF-DETR model on a Roboflow dataset, using a Kaggle GPU. It then measures **counting accuracy** on the test photos: average error, and the share of photos counted within ±2%, which the blueprint's launch gate needs to be at least 85%. Finally it exports the model to ONNX.

| Job | Template | Roboflow dataset |
|---|---|---|
| `pipe` | Construction → Pipes | hiral / pipe-counting-4rbib v1 |
| `rebar` | Construction → Rebar ends | depo-rwawy / rebar-bixqx v6 |

## Dataset check (December 2026)

- **pipe** (hiral / pipe-counting-4rbib): the project has ~560,000 labels (366,844 round "circle", plus square "S w h t" and rectangular "R w h t" tubes by size), but its only published version, v1, was generated before labelling and has **0 labels**. Fork the project into your own Roboflow workspace, generate a new version, and put its workspace, project and version into the jobs below.

## Pipe and tube jobs (same forked dataset)

| Job | Template | Classes trained |
|---|---|---|
| `pipe` | Pipes | round only (`circle`) |
| `tube` | Square and rectangular tubes | every `S` and `R` size, merged as one |
| `mixed` | Mixed stock | `round`, `square`, `rectangular`, counted separately |

The `classes` field of a job maps the class names to train to the dataset's label names; anything not listed is dropped.
- **rebar** (depo-rwawy / rebar-bixqx v6): 2,103 labelled photos, but **half its boxes are exact duplicates** (some bars labelled 2-4 times). Real counts: median 147 bars per test photo, at most 397; 2 of 210 test photos exceed RF-DETR's 300 per pass. `train.py` now removes the duplicates before training.

## Rebar model in the app (RF-DETR Base, 50 epochs, trained on the duplicated labels)

Shipped as `app/src/main/assets/models/rebar-rfdetr-base-int8.onnx` (int8, 29.9 MB). Measured on all 210 real test photos against the real (distinct) bar counts (per-photo results: `rebar-eval-test.json`):

| | Raw output | Duplicate boxes removed (what the app does) |
|---|---|---|
| Within ±2% (launch gate: 85%) | 94 (45%) | 162 (77%) |
| Exact | 43 | 83 |
| Mean error | 36% | 1.6% |

The score threshold (0.5) and duplicate overlap (IoU 0.5) were chosen on the 422 validation photos (best: 80.6%) and scored on test once. Tuning can't close the gap: the model learned to box some bars twice from the duplicated labels. Retraining with this `train.py` (duplicates removed) is the next step. Counting in tiles was tried and rejected: tiles enlarge the bars and the model then over-counts (247 bars came out as 444).

## One-time setup

1. Install the Kaggle tool: `pip install kaggle`
2. Save your Kaggle token (starts with `KGAT_`, from kaggle.com → Settings → API → Generate New Token):
   `mkdir -p ~/.kaggle && nano ~/.kaggle/access_token` (paste the token, save, then `chmod 600 ~/.kaggle/access_token`)
3. Your Kaggle phone number must be verified, or GPU and internet are switched off for the job.

## Each run

```bash
python3 training/push.py pipe
```

The first time, it asks for your Roboflow API key (hidden as you type) and keeps it in `~/.config/countai/roboflow_key`. The key goes only into the private Kaggle job, never into this repository.

Then:

```bash
kaggle kernels status haileyesusbeyene/countai-pipe-rfdetr
kaggle kernels output haileyesusbeyene/countai-pipe-rfdetr -p ./model/pipe
```

The output holds `checkpoint_best_total.pth` (the model), `count_eval.json` (counting accuracy) and the ONNX export. Don't commit the model files to git. Share `count_eval.json` with Claude to decide whether the template passes the launch gate.

To add a job, copy a file in `jobs/` and change the Roboflow dataset and template.
