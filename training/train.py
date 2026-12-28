# Qotari AI: train an RF-DETR counting model on a Roboflow dataset, then measure counting accuracy.
# Runs as a private Kaggle script with GPU and internet.
import json, os, subprocess, sys, time

CATEGORY = "__CATEGORY__"
TEMPLATE = "__TEMPLATE__"
ROBOFLOW_API_KEY = "__ROBOFLOW_KEY__"  # filled in by push.py on your laptop, never committed
ROBOFLOW_WORKSPACE = "__WORKSPACE__"
ROBOFLOW_PROJECT = "__PROJECT__"
ROBOFLOW_VERSION = __VERSION__

EPOCHS = __EPOCHS__
BATCH_SIZE = 4
GRAD_ACCUM_STEPS = 4      # effective batch 16
LR = 1e-4
THRESHOLD = 0.5           # confidence above which a detection counts as one item
OUT_DIR = f"/kaggle/working/{CATEGORY}_{TEMPLATE}_rfdetr"
RESUME_FROM = None
# Which of the dataset's label classes to train on, as {"new class": ["dataset class", ...]}. Empty = all, as labelled.
CLASS_MAP = __CLASS_MAP__

def log(msg):
    print(f"[countai {time.strftime('%H:%M:%S')}] {msg}", flush=True)

log("installing rfdetr and roboflow")
subprocess.run([sys.executable, "-m", "pip", "install", "-q", "rfdetr", "roboflow"], check=True)

import torch
log(f"GPU: {torch.cuda.get_device_name(0) if torch.cuda.is_available() else 'NONE - training on CPU will be very slow'}")

from roboflow import Roboflow
rf = Roboflow(api_key=ROBOFLOW_API_KEY)
ds = rf.workspace(ROBOFLOW_WORKSPACE).project(ROBOFLOW_PROJECT).version(ROBOFLOW_VERSION).download(
    "coco", location="/kaggle/working/data", overwrite=True)
data_dir = ds.location

# Keep only the classes this job counts, renamed and merged as CLASS_MAP says (e.g. all pipe sizes -> "tube").
if CLASS_MAP:
    for split in ("train", "valid", "test"):
        p = os.path.join(data_dir, split, "_annotations.coco.json")
        if not os.path.exists(p):
            continue
        a = json.load(open(p))
        by_name = {c["name"]: c["id"] for c in a["categories"]}
        missing = [n for names in CLASS_MAP.values() for n in names if n not in by_name]
        if missing:
            sys.exit(f"{split}: dataset has no class {missing}; it has {sorted(by_name)}")
        new_id = {by_name[n]: i for i, names in enumerate(CLASS_MAP.values()) for n in names}
        before = len(a["annotations"])
        a["annotations"] = [dict(x, category_id=new_id[x["category_id"]]) for x in a["annotations"] if x["category_id"] in new_id]
        a["categories"] = [{"id": i, "name": n, "supercategory": "none"} for i, n in enumerate(CLASS_MAP)]
        json.dump(a, open(p, "w"))
        log(f"{split}: kept {len(a['annotations'])} of {before} boxes as {list(CLASS_MAP)}")

# Some Roboflow exports label the same item 2-4 times (rebar-bixqx v6: half its boxes are exact copies).
# Training on that teaches the model to box one item twice, so keep one box per distinct position.
for split in ("train", "valid", "test"):
    p = os.path.join(data_dir, split, "_annotations.coco.json")
    if not os.path.exists(p):
        continue
    a = json.load(open(p))
    seen, keep = set(), []
    for x in a["annotations"]:
        key = (x["image_id"], tuple(round(v, 1) for v in x["bbox"]))
        if key not in seen:
            seen.add(key)
            keep.append(x)
    if len(keep) != len(a["annotations"]):
        log(f"{split}: removed {len(a['annotations']) - len(keep)} duplicate boxes, kept {len(keep)}")
        a["annotations"] = keep
        json.dump(a, open(p, "w"))
for split in ("train", "valid", "test"):
    p = os.path.join(data_dir, split, "_annotations.coco.json")
    if os.path.exists(p):
        a = json.load(open(p))
        log(f"{split}: {len(a['images'])} images, {len(a['annotations'])} boxes")
    else:
        log(f"{split}: missing")

train_ann = json.load(open(os.path.join(data_dir, "train", "_annotations.coco.json")))
if not train_ann["annotations"]:
    sys.exit("The training photos have no labels. Use a dataset version that was generated after labelling.")

from rfdetr import RFDETRBase
os.makedirs(OUT_DIR, exist_ok=True)
n_gpu = torch.cuda.device_count()
# Per-GPU batch stays BATCH_SIZE; split the accumulation across GPUs so the effective batch stays
# BATCH_SIZE * GRAD_ACCUM_STEPS (16) whether the machine has one GPU or two.
accum = max(1, GRAD_ACCUM_STEPS // max(1, n_gpu))
kw = dict(dataset_dir=data_dir, epochs=EPOCHS, batch_size=BATCH_SIZE, grad_accum_steps=accum,
          lr=LR, output_dir=OUT_DIR)
if RESUME_FROM:
    kw["resume"] = RESUME_FROM
log(f"training on {n_gpu} GPU(s), effective batch {BATCH_SIZE * accum * max(1, n_gpu)}: {kw}")
t0 = time.time()
trained = False
if n_gpu > 1:
    # One process per GPU (PyTorch DDP). torchrun sets RANK / WORLD_SIZE / LOCAL_RANK, which RF-DETR reads.
    worker = "/kaggle/working/ddp_train.py"
    with open(worker, "w") as f:
        f.write("import json\nfrom rfdetr import RFDETRBase\n"
                f"RFDETRBase().train(**json.loads({json.dumps(json.dumps(kw))}))\n")
    r = subprocess.run(["torchrun", "--standalone", f"--nproc_per_node={n_gpu}", worker])
    trained = r.returncode == 0
    if not trained:
        log(f"multi-GPU training failed (exit {r.returncode}); falling back to one GPU")
        kw["grad_accum_steps"] = GRAD_ACCUM_STEPS
if not trained:
    RFDETRBase().train(**kw)
log(f"training finished in {(time.time() - t0) / 60:.1f} min")

# Counting accuracy on photos the model never trained on.
best = os.path.join(OUT_DIR, "checkpoint_best_total.pth")
if not os.path.exists(best):
    sys.exit(f"no trained checkpoint at {best}: training did not save a model")
model = RFDETRBase(pretrain_weights=best)
split = "test" if os.path.exists(os.path.join(data_dir, "test", "_annotations.coco.json")) else "valid"
ann = json.load(open(os.path.join(data_dir, split, "_annotations.coco.json")))
truth = {im["id"]: 0 for im in ann["images"]}
for a in ann["annotations"]:
    truth[a["image_id"]] += 1
rows = []
from PIL import Image
for im in ann["images"]:
    det = model.predict(Image.open(os.path.join(data_dir, split, im["file_name"])).convert("RGB"), threshold=THRESHOLD)
    pred, true = len(det), truth[im["id"]]
    rows.append({"image": im["file_name"], "true": true, "pred": pred})
n = len(rows)
abs_err = [abs(r["pred"] - r["true"]) for r in rows]
within2 = sum(1 for r in rows if abs(r["pred"] - r["true"]) <= max(1, 0.02 * r["true"]))
exact = sum(1 for r in rows if r["pred"] == r["true"])
summary = {
    "template": TEMPLATE, "split": split, "images": n, "threshold": THRESHOLD,
    "mean_abs_error": round(sum(abs_err) / n, 2) if n else None,
    "mean_pct_error": round(100 * sum(e / max(1, r["true"]) for e, r in zip(abs_err, rows)) / n, 2) if n else None,
    "within_2pct_share": round(within2 / n, 3) if n else None,
    "exact_share": round(exact / n, 3) if n else None,
    "launch_gate_85pct_within_2pct": bool(n and within2 / n >= 0.85),
}
json.dump({"summary": summary, "per_image": rows}, open(os.path.join(OUT_DIR, "count_eval.json"), "w"), indent=1)
log(f"COUNT EVAL {json.dumps(summary)}")

try:
    model.export(output_dir=OUT_DIR)
    log("exported ONNX")
except Exception as e:
    log(f"ONNX export failed: {e}")

# Keep the output small: drop the dataset copy and intermediate checkpoints.
subprocess.run(["rm", "-rf", "/kaggle/working/data"])
for f in os.listdir(OUT_DIR):
    if f.startswith("checkpoint") and f.endswith(".pth") and f not in ("checkpoint_best_total.pth", "checkpoint.pth"):
        os.remove(os.path.join(OUT_DIR, f))
log("done: " + ", ".join(sorted(os.listdir(OUT_DIR))))
