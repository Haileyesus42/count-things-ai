# Training on Kaggle from your laptop

Each job trains an RF-DETR model on a Roboflow dataset, using a Kaggle GPU. It then measures **counting accuracy** on the test photos: average error, and the share of photos counted within ±2%, which the blueprint's launch gate needs to be at least 85%. Finally it exports the model to ONNX.

| Job | Template | Roboflow dataset |
|---|---|---|
| `pipe` | Construction → Pipes | hiral / pipe-counting-4rbib v1 |
| `rebar` | Construction → Rebar ends | depo-rwawy / rebar-bixqx v6 |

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
