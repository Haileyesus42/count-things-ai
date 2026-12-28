#!/usr/bin/env python3
"""Send a Qotari AI training job to Kaggle's GPU from your laptop.

    python3 training/push.py pipe      # or: rebar

The first run asks for your Roboflow API key and saves it in ~/.config/countai/roboflow_key
(readable only by you). The key goes into the private Kaggle job, never into this repository.
"""
import getpass, json, os, pathlib, shutil, subprocess, sys, tempfile

KAGGLE_USER = "haileyesusbeyene"
HERE = pathlib.Path(__file__).resolve().parent
KEY_FILE = pathlib.Path.home() / ".config" / "countai" / "roboflow_key"


def roboflow_key() -> str:
    if KEY_FILE.exists():
        return KEY_FILE.read_text().strip()
    key = getpass.getpass("Roboflow API key (input hidden): ").strip()
    if not key:
        sys.exit("No key given.")
    KEY_FILE.parent.mkdir(parents=True, exist_ok=True)
    KEY_FILE.write_text(key)
    KEY_FILE.chmod(0o600)
    print(f"Saved to {KEY_FILE}")
    return key


def main() -> None:
    jobs = sorted(p.stem for p in (HERE / "jobs").glob("*.json"))
    if len(sys.argv) != 2 or sys.argv[1] not in jobs:
        sys.exit(f"Usage: python3 training/push.py <job>   jobs: {', '.join(jobs)}")
    name = sys.argv[1]
    job = json.loads((HERE / "jobs" / f"{name}.json").read_text())
    if "YOUR-" in job["roboflow_workspace"] + job["roboflow_project"]:
        sys.exit(f"Fill in your Roboflow workspace, project and version in training/jobs/{name}.json first.")
    if not shutil.which("kaggle"):
        sys.exit("The Kaggle tool is missing. Install it with: pip install kaggle")

    script = (HERE / "train.py").read_text()
    for k, v in {
        "__ROBOFLOW_KEY__": roboflow_key(), "__CATEGORY__": job["category"], "__TEMPLATE__": job["template"],
        "__WORKSPACE__": job["roboflow_workspace"], "__PROJECT__": job["roboflow_project"],
        "__VERSION__": str(job["roboflow_version"]), "__EPOCHS__": str(job["epochs"]),
        "__CLASS_MAP__": json.dumps(job.get("classes", {})),
    }.items():
        script = script.replace(k, v)

    slug = f"countai-{name}-rfdetr"
    with tempfile.TemporaryDirectory() as tmp:
        os.chmod(tmp, 0o700)
        (pathlib.Path(tmp) / "train.py").write_text(script)
        (pathlib.Path(tmp) / "kernel-metadata.json").write_text(json.dumps({
            "id": f"{KAGGLE_USER}/{slug}", "title": slug, "code_file": "train.py", "language": "python",
            "kernel_type": "script", "is_private": True, "enable_gpu": True, "enable_internet": True,
            "machine_shape": "NvidiaTeslaT4",  # GPU T4 x2
            "dataset_sources": [], "competition_sources": [], "kernel_sources": [],
        }, indent=1))
        subprocess.run(["kaggle", "kernels", "push", "-p", tmp, "--accelerator", "NvidiaTeslaT4"], check=True)

    print(f"""
Started. Training runs on Kaggle; you can close the laptop.
  Check progress:   kaggle kernels status {KAGGLE_USER}/{slug}
  Download results: kaggle kernels output {KAGGLE_USER}/{slug} -p ./model/{name}
The accuracy numbers are in ./model/{name}/.../count_eval.json once it finishes.""")


if __name__ == "__main__":
    main()
